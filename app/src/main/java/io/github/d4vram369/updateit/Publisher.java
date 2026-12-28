package io.github.d4vram369.updateit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.function.Consumer;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Publica etiquetas con la clave del administrador. La clave se cifra en este móvil y no entra en el backup. */
final class Publisher {
    static final String REPO = "D4vRAM369/D4vRAM-Updater-labels";
    private static final String API = "https://api.github.com/repos/" + REPO;
    private static final String KEY = "labels-token", CIPHER = "AES/GCM/NoPadding";

    private Publisher() {}

    private static final class Refused extends IOException {
        Refused(String reason) { super(reason); }
    }

    private static SharedPreferences store(Context c) {
        return c.getSharedPreferences("admin", Context.MODE_PRIVATE);
    }

    static boolean enabled(Context c) { return store(c).contains("token"); }
    static void forget(Context c) { store(c).edit().clear().apply(); }

    private static SecretKey key() throws GeneralSecurityException, IOException {
        KeyStore keys = KeyStore.getInstance("AndroidKeyStore");
        keys.load(null);
        if (keys.getKey(KEY, null) instanceof SecretKey saved) return saved;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }

    static String encrypt(String plain) throws GeneralSecurityException, IOException {
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.ENCRYPT_MODE, key());
        return Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP) + ":"
                + Base64.encodeToString(cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);
    }

    static String decrypt(String saved) throws GeneralSecurityException, IOException {
        String[] parts = saved.split(":");
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)));
        return new String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), StandardCharsets.UTF_8);
    }

    /** Comprueba que la clave puede escribir y la guarda. El resultado es un mensaje de error o null. */
    static void save(Context c, String token, Consumer<String> done) {
        run(c, done, () -> {
            // Una clave clásica daría acceso a todos los repositorios, también a los privados.
            if (!token.startsWith("github_pat_"))
                throw new Refused("Usa un token «fine-grained». Empieza por github_pat_.");
            // Un blob suelto exige permiso de escritura y no cambia ningún archivo.
            send(token, "POST", "/git/blobs", new JSONObject().put("content", ""));
            store(c).edit().putString("token", encrypt(token)).apply();
        });
    }

    static void publish(Context c, String app, String labels, Consumer<String> done) {
        run(c, done, () -> {
            String token = decrypt(store(c).getString("token", ""));
            JSONObject file = send(token, "GET", "/contents/labels.json", null);
            JSONObject all = new JSONObject(new String(
                    Base64.decode(file.getString("content"), Base64.DEFAULT), StandardCharsets.UTF_8));
            if (labels.isEmpty()) all.remove(app);
            else all.put(app, new JSONArray(labels.split(Labels.SEPARATOR)));
            // El sha hace que GitHub rechace el cambio si otro dispositivo publicó entretanto.
            send(token, "PUT", "/contents/labels.json", new JSONObject()
                    .put("message", app + ": " + (labels.isEmpty() ? "sin etiquetas" : labels))
                    .put("sha", file.getString("sha"))
                    .put("content", Base64.encodeToString((all.toString(2) + "\n")
                            .getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP)));
            Sync.storeLabels(c, all);
        });
    }

    static HttpURLConnection labels(Context c) throws IOException, GeneralSecurityException {
        // La copia pública tarda unos minutos en renovarse. Quien publica lee la fuente original.
        HttpURLConnection conn = Sync.connect(API + "/contents/labels.json", null);
        conn.setRequestProperty("Accept", "application/vnd.github.raw+json");
        conn.setRequestProperty("Authorization", "Bearer " + decrypt(store(c).getString("token", "")));
        return conn;
    }

    private static JSONObject send(String token, String method, String path, JSONObject body)
            throws IOException, JSONException {
        HttpURLConnection conn = Sync.connect(API + path, null);
        try {
            conn.setRequestMethod(method);
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            if (body != null) {
                conn.setDoOutput(true);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = conn.getResponseCode();
            if (code == 200 || code == 201) return new JSONObject(Sync.read(conn.getInputStream(), 256 * 1024));
            throw new Refused(switch (code) {
                case 401 -> "GitHub no acepta la clave. Puede haber caducado.";
                case 403, 404 -> "La clave no puede escribir en " + REPO + ".";
                case 409 -> "Otro cambio se publicó a la vez. Inténtalo de nuevo.";
                default -> "GitHub respondió con el error " + code + ".";
            });
        } finally {
            conn.disconnect();
        }
    }

    private interface Task { void run() throws IOException, JSONException, GeneralSecurityException; }

    private static void run(Context c, Consumer<String> done, Task task) {
        Sync.WORKER.submit(() -> {
            String error = null;
            try {
                task.run();
            } catch (Refused refused) {
                error = refused.getMessage();
            } catch (IOException | JSONException offline) {
                error = "No se pudo conectar con GitHub.";
            } catch (GeneralSecurityException | RuntimeException unreadable) {
                error = "No se pudo usar la clave guardada. Vuelve a introducirla en Ajustes.";
            }
            String result = error;
            new Handler(Looper.getMainLooper()).post(() -> done.accept(result));
        });
    }
}
