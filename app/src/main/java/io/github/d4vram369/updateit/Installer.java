package io.github.d4vram369.updateit;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.net.ssl.HttpsURLConnection;

/** Solo se entrega un APK después de validar el archivo privado contra el catálogo incluido. */
public final class Installer {
    private static final String FILES = "com.google.android.apps.nbu.files";
    private static final long LIMIT = 256L * 1024 * 1024;

    private Installer() {}

    private static String resolve(Context context, String preference) {
        PackageManager pm = context.getPackageManager();
        boolean nativeInstaller = false;
        try {
            nativeInstaller = pm.getPackageInstaller() != null;
        } catch (UnsupportedOperationException unavailable) {
            // Solo la ausencia del servicio permite probar la siguiente vía.
        }
        return route(preference, nativeInstaller, pm.getLaunchIntentForPackage(FILES) != null,
                new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).resolveActivity(pm) != null);
    }

    // El instalador nativo va primero porque es el único que no obliga a buscar el archivo.
    static String route(String preference, boolean nativeInstaller, boolean files, boolean system) {
        boolean auto = "auto".equals(preference);
        if (nativeInstaller && (auto || "native".equals(preference))) return "native";
        if (files && (auto || "files".equals(preference))) return "files";
        if (system && (auto || "system".equals(preference))) return "system";
        return "";
    }

    static String steps(String route, String filename) {
        if ("files".equals(route))
            return "En Files de Google:\n\n"
                    + "1. Baja y toca Almacenamiento interno.\n"
                    + "2. Entra en Download (o Descargas) y después en D4vRAM-Updater.\n"
                    + "3. Toca " + filename + "\n"
                    + "4. Pulsa Instalar.\n\n"
                    + "Si Android pide permiso para Files, actívalo y vuelve atrás.";
        return "1. Abre la carpeta Descargas → D4vRAM-Updater.\n"
                + "2. Toca " + filename + "\n"
                + "3. Pulsa Instalar.\n\n"
                + "Si Android pide permiso para este gestor, actívalo y vuelve atrás.";
    }

    private static String title(String route) {
        switch (route) {
            case "files": return "Files de Google";
            case "native": return "Instalador nativo";
            case "system": return "Gestor de archivos del sistema";
            default: return "No disponible";
        }
    }

    public static String methodName(Context context, String method) {
        return title(resolve(context, method));
    }

    public static void start(Activity activity, String repo, String packageName, String sha256,
                             String url, String method, boolean wifiOnly, Runnable finished) {
        String route = resolve(activity, method);
        if (route.isEmpty()) {
            message(activity, "Método no disponible. Elige otra opción en Ajustes.");
            finished.run();
            return;
        }
        if ("native".equals(route) && !activity.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity).setTitle("Autorizar el instalador")
                    .setMessage("Android necesita tu permiso para instalar desde D4vRAM-Updater. "
                            + "Si decides concederlo, vuelve y pulsa de nuevo para instalar.")
                    .setPositiveButton("Abrir ajustes", (dialog, which) -> {
                        try {
                            activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + activity.getPackageName())));
                        } catch (ActivityNotFoundException | SecurityException unavailable) {
                            message(activity, "Consulta Instalar apps desconocidas en Ajustes de Android.");
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .setOnDismissListener(dialog -> finished.run()).show();
            return;
        }
        String explanation = "native".equals(route)
                ? "Android te pedirá confirmar la instalación."
                : "Tendrás que buscar y abrir el APK. Al terminar la descarga verás los pasos.";
        new AlertDialog.Builder(activity).setTitle(repo)
                .setMessage(("auto".equals(method) ? "Automático → " : "") + title(route)
                        + "\n\n" + explanation + "\n\nPlay Protect puede analizar o bloquear el APK.")
                .setPositiveButton("Descargar y verificar", (dialog, which) ->
                        prepare(activity, repo, packageName, sha256, url, route, wifiOnly, finished))
                .setNegativeButton("Cancelar", (dialog, which) -> finished.run())
                .setOnCancelListener(dialog -> finished.run()).show();
    }

    private static void prepare(Activity activity, String repo, String packageName, String sha256,
                                String url, String route, boolean wifiOnly, Runnable finished) {
        AtomicBoolean cancelled = new AtomicBoolean();
        AlertDialog progress = new AlertDialog.Builder(activity).setTitle(repo)
                .setMessage("Descargando y verificando el APK…")
                .setNegativeButton("Cancelar", (d, w) -> cancelled.set(true))
                .setOnCancelListener(d -> cancelled.set(true)).show();
        new Thread(() -> {
            File apk = null;
            String saved = null;
            String error = null;
            try {
                apk = File.createTempFile("updateit-", ".apk", activity.getCacheDir());
                download(activity, repo, url, apk, wifiOnly, cancelled);
                PackageInfo info = verify(activity.getPackageManager(), apk, packageName, sha256);
                if (activity.isDestroyed() || activity.isFinishing()) return;
                if ("native".equals(route)) {
                    install(activity, apk, packageName, cancelled);
                } else {
                    saved = publish(activity.getContentResolver(), apk,
                            repo + "-" + info.getLongVersionCode() + ".apk", cancelled);
                }
            } catch (InstallFailure reason) {
                error = reason.getMessage();
            } catch (SecurityException denied) {
                error = "Android no permite esta operación. Comprueba los permisos.";
            } catch (Exception failure) {
                error = "No se pudo preparar el APK. Revisa la conexión y el espacio disponible.";
            } finally {
                if (apk != null) apk.delete();
            }
            String filename = saved;
            String problem = error;
            activity.runOnUiThread(() -> {
                if (activity.isDestroyed() || activity.isFinishing()) return;
                progress.dismiss();
                if (cancelled.get()) {
                    finished.run();
                } else if (problem != null) {
                    message(activity, problem);
                    finished.run();
                } else if (filename != null) {
                    openDownloads(activity, route, filename, finished);
                } else {
                    finished.run();
                }
            });
        }, "D4vRAM-Updater-APK").start();
    }

    private static void openDownloads(Activity activity, String route, String filename, Runnable finished) {
        new AlertDialog.Builder(activity).setTitle("APK verificado")
                .setMessage(steps(route, filename))
                .setPositiveButton("files".equals(route) ? "Abrir Files de Google" : "Abrir Descargas",
                        (dialog, which) -> {
                            Intent intent = "files".equals(route)
                                    ? activity.getPackageManager().getLaunchIntentForPackage(FILES)
                                    : new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS);
                            try {
                                if (intent == null) throw new ActivityNotFoundException();
                                activity.startActivity(intent);
                            } catch (ActivityNotFoundException | SecurityException unavailable) {
                                message(activity, "Abre el archivo en Descargas → D4vRAM-Updater con tu gestor.");
                            }
                        })
                .setNegativeButton("Más tarde", null)
                .setOnDismissListener(dialog -> finished.run()).show();
    }

    // Los mensajes de bibliotecas pueden contener rutas locales o URL temporales de descarga.
    private static final class InstallFailure extends RuntimeException {
        private static final long serialVersionUID = 1L;
        InstallFailure(String message) { super(message); }
    }

    private static void require(boolean valid, String reason) {
        if (!valid) throw new InstallFailure(reason);
    }

    // El origen se limita al repositorio de la ficha. Las redirecciones solo pueden llegar al CDN de GitHub.
    static boolean trusted(URI uri, String repo, boolean redirect) {
        if (!"https".equals(uri.getScheme()) || uri.getRawUserInfo() != null
                || uri.getPort() != -1 || uri.getFragment() != null) return false;
        if (redirect && ("release-assets.githubusercontent.com".equals(uri.getHost())
                || "objects.githubusercontent.com".equals(uri.getHost()))) return true;
        String path = uri.getRawPath();
        return "github.com".equals(uri.getHost()) && repo.matches("[a-zA-Z0-9._-]+")
                && path.startsWith("/D4vRAM369/" + repo + "/releases/download/")
                && path.toLowerCase(Locale.ROOT).endsWith(".apk")
                && !path.contains("/../") && !path.toLowerCase(Locale.ROOT).contains("%2e");
    }

    private static void download(Context context, String repo, String url, File file, boolean wifiOnly,
                                 AtomicBoolean cancelled) throws IOException {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        Network network = manager.getActiveNetwork();
        require(network != null, "Sin conexión a Internet.");
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
        require(!wifiOnly || (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)),
                "Espera a tener Wi-Fi o cambia la preferencia en Ajustes.");
        URI uri = URI.create(url);
        for (int hop = 0; hop <= 4; hop++) {
            require(trusted(uri, repo, hop > 0), "El enlace de descarga no pertenece al origen esperado.");
            // Fijar la conexión para no pasar a datos móviles si desaparece la red Wi-Fi.
            HttpsURLConnection connection = (HttpsURLConnection) network.openConnection(uri.toURL());
            try {
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(30000);
                connection.setInstanceFollowRedirects(false);
                connection.setRequestProperty("Accept-Encoding", "identity");
                int code = connection.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String target = connection.getHeaderField("Location");
                    require(target != null, "Enlace de descarga incompleto.");
                    uri = uri.resolve(target);
                    continue;
                }
                require(code == 200, "GitHub no pudo servir el APK (HTTP " + code + ").");
                long size = connection.getContentLengthLong();
                require(size <= LIMIT, "El APK supera el límite de 256 MiB.");
                if (size > 0) {
                    StorageManager storage = context.getSystemService(StorageManager.class);
                    require(storage.getAllocatableBytes(storage.getUuidForPath(file)) >= size,
                            "Espacio insuficiente para el APK.");
                }
                try (InputStream input = connection.getInputStream();
                     FileOutputStream output = new FileOutputStream(file)) {
                    copy(input, output, cancelled);
                }
                require(size < 0 || size == file.length(), "La descarga quedó incompleta.");
                return;
            } finally {
                connection.disconnect();
            }
        }
        throw new InstallFailure("Demasiadas redirecciones en la descarga.");
    }

    private static void copy(InputStream input, OutputStream output, AtomicBoolean cancelled) throws IOException {
        byte[] buffer = new byte[65536];
        long total = 0;
        int n;
        while ((n = input.read(buffer)) != -1) {
            require(!cancelled.get(), "Descarga cancelada.");
            total += n;
            require(total <= LIMIT, "El APK supera el límite de 256 MiB.");
            output.write(buffer, 0, n);
        }
    }

    private static PackageInfo verify(PackageManager pm, File apk, String expectedPackage, String fingerprint)
            throws Exception {
        PackageInfo candidate = pm.getPackageArchiveInfo(apk.getPath(), PackageManager.GET_SIGNING_CERTIFICATES);
        require(candidate != null && expectedPackage.equals(candidate.packageName),
                "El archivo no corresponde a esta aplicación.");
        require(candidate.applicationInfo != null && candidate.applicationInfo.minSdkVersion <= Build.VERSION.SDK_INT,
                "Esta versión necesita un Android más reciente.");
        checkSigner(candidate, fingerprint);
        try {
            PackageInfo current = pm.getPackageInfo(expectedPackage, PackageManager.GET_SIGNING_CERTIFICATES);
            checkSigner(current, fingerprint);
            require(candidate.getLongVersionCode() > current.getLongVersionCode(),
                    "La versión instalada es igual o más reciente.");
        } catch (PackageManager.NameNotFoundException firstInstall) {
            // El primer APK también debe coincidir con la firma fijada en el catálogo.
        }
        try (ZipFile zip = new ZipFile(apk)) {
            boolean hasLibraries = false;
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                String path = entries.nextElement().getName();
                if (!path.startsWith("lib/") || !path.endsWith(".so")) continue;
                hasLibraries = true;
                String abi = path.split("/")[1];
                if (Arrays.asList(Build.SUPPORTED_ABIS).contains(abi)) return candidate;
            }
            require(!hasLibraries, "Este APK no admite la arquitectura de tu dispositivo.");
        }
        return candidate;
    }

    private static void checkSigner(PackageInfo info, String fingerprint) throws Exception {
        Signature[] signatures = info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners();
        require(signatures != null && signatures.length == 1, "No se reconoce la firma del APK.");
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray());
        StringBuilder actual = new StringBuilder();
        for (byte b : digest) actual.append(String.format(Locale.ROOT, "%02X", b));
        require(actual.toString().equalsIgnoreCase(fingerprint),
                "La firma no coincide con la del catálogo. Instalación detenida.");
    }

    private static String publish(ContentResolver resolver, File apk, String name, AtomicBoolean cancelled)
            throws IOException {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, name);
        values.put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive");
        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/D4vRAM-Updater/");
        values.put(MediaStore.Downloads.IS_PENDING, 1);
        Uri item = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        require(item != null, "No se pudo crear el archivo en Descargas.");
        boolean published = false;
        try {
            try (InputStream in = new FileInputStream(apk); OutputStream out = resolver.openOutputStream(item)) {
                require(out != null, "No se pudo escribir en Descargas.");
                copy(in, out, cancelled);
            }
            // MediaStore puede añadir un sufijo si ya existe un archivo con ese nombre.
            try (Cursor cursor = resolver.query(item, new String[]{MediaStore.Downloads.DISPLAY_NAME}, null, null, null)) {
                require(cursor != null && cursor.moveToFirst(), "No se pudo consultar la descarga.");
                name = cursor.getString(0);
            }
            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);
            require(!cancelled.get() && resolver.update(item, values, null, null) == 1,
                    "No se pudo publicar la descarga.");
            published = true;
            return name;
        } finally {
            if (!published) resolver.delete(item, null, null);
        }
    }

    private static void install(Context context, File apk, String packageName, AtomicBoolean cancelled)
            throws IOException {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(packageName);
        params.setSize(apk.length());
        if (Build.VERSION.SDK_INT >= 31)
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
        int sessionId = installer.createSession(params);
        boolean committed = false;
        try (PackageInstaller.Session session = installer.openSession(sessionId)) {
            try (InputStream input = new FileInputStream(apk);
                 OutputStream output = session.openWrite("base.apk", 0, apk.length())) {
                copy(input, output, cancelled);
                session.fsync(output);
            }
            // Android completa el resultado en este intent explícito dirigido al receptor privado.
            Intent result = new Intent(context, Result.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent callback = PendingIntent.getBroadcast(context, sessionId, result, flags);
            require(!cancelled.get(), "Instalación cancelada.");
            session.commit(callback.getIntentSender());
            committed = true;
        } finally {
            if (!committed) installer.abandonSession(sessionId);
        }
    }

    public static final class Result extends BroadcastReceiver {
        @SuppressWarnings("deprecation") // La sobrecarga con el tipo solo existe desde Android 13.
        private static Intent confirmation(Intent result) {
            if (Build.VERSION.SDK_INT >= 33)
                return result.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
            return result.getParcelableExtra(Intent.EXTRA_INTENT);
        }

        @Override public void onReceive(Context context, Intent intent) {
            int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent confirmation = confirmation(intent);
                if (confirmation != null) {
                    try {
                        context.startActivity(confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        return;
                    } catch (ActivityNotFoundException | SecurityException unavailable) {
                        // Nunca recurrir a otro método tras una denegación del sistema.
                    }
                }
                message(context, "No se pudo abrir la confirmación de Android.");
            } else if (status == PackageInstaller.STATUS_SUCCESS) {
                message(context, "Instalación completada.");
            } else if (status == PackageInstaller.STATUS_FAILURE_ABORTED) {
                message(context, "Instalación cancelada.");
            } else if (status == PackageInstaller.STATUS_FAILURE_STORAGE) {
                message(context, "Espacio insuficiente para instalar.");
            } else if (status == PackageInstaller.STATUS_FAILURE_BLOCKED) {
                message(context, "Android ha bloqueado la instalación.");
            } else if (status == PackageInstaller.STATUS_FAILURE) {
                // Error sin causa concreta: Files puede servir. Un bloqueo o un rechazo nunca llegan aquí.
                message(context, "Android no pudo instalar este APK. Puedes probar con Files de Google "
                        + "en Ajustes → Método de instalación.");
            } else {
                message(context, "Android no pudo instalar este APK.");
            }
        }
    }

    private static void message(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }
}
