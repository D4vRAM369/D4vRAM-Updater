package io.github.d4vram369.updateit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.JsonReader;
import android.util.JsonToken;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** La copia solo contiene preferencias conocidas. El catálogo y sus firmas quedan fuera. */
final class Backup {
    private static final int EXPORT = 410, IMPORT = 411;
    private static final int LIMIT = 64 * 1024;
    private static final String SCHEMA = "schemaVersion";

    private Backup() {}

    static void show(MainActivity a) {
        LinearLayout header = a.box(false);
        header.setGravity(Gravity.CENTER);
        a.pad(header, 0, 20);
        header.addView(a.image(R.drawable.ic_backup, 58, a.lavender));
        header.addView(a.text("Copia de seguridad", 23, a.ink, true),-2,-2);
        a.body.addView(header);
        a.section("Contenido");
        LinearLayout content = a.card();
        TextView summary = a.text("Tema, método de instalación, preferencias, avisos y etiquetas de tus "
                + a.apps.size() + " apps. Se excluyen APK, credenciales y datos de las aplicaciones.",
                15, a.ink, false);
        a.pad(summary, 0, 12);
        content.addView(summary);
        a.section("Archivo JSON");
        a.body.addView(a.primary("Crear copia de seguridad", () -> choose(a, EXPORT)));
        a.entry(a.body, R.drawable.ic_download, "Restaurar copia", "Revisar antes de reemplazar",
                () -> choose(a, IMPORT));
        a.paragraph("Elige dónde guardar el archivo. Las preferencias se guardan en texto legible.");
    }

    private static void choose(MainActivity a, int request) {
        Intent picker = new Intent(request == EXPORT ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .setType(request == EXPORT ? "application/json" : "*/*")
                .addCategory(Intent.CATEGORY_OPENABLE);
        if (request == EXPORT) picker.putExtra(Intent.EXTRA_TITLE, "D4vRAM-Updater.backup.json");
        try {
            a.startActivityForResult(picker, request);
        } catch (ActivityNotFoundException unavailable) {
            a.toast("No se encontró el selector de archivos de Android.");
        }
    }

    private static Map<String, Object> defaults(MainActivity a) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(SCHEMA, 1);
        values.put("bell", true);
        values.put("wifi", true);
        values.put("flask", false);
        values.put("light", false);
        values.put("interval", 12);
        values.put("method", "auto");
        for (JSONObject app : a.apps) {
            values.put("notify:" + app.optString("repo"), true);
            values.put("labels:" + app.optString("repo"), "");
        }
        return values;
    }

    static void result(MainActivity a, int request, int code, Intent data) {
        if ((request != EXPORT && request != IMPORT) || code != Activity.RESULT_OK) return;
        Uri uri = data == null ? null : data.getData();
        if (uri == null || !"content".equals(uri.getScheme())) {
            a.toast("Selecciona un documento válido.");
            return;
        }
        Map<String, Object> fields = defaults(a);
        new Thread(() -> {
            try {
                if (request == EXPORT) {
                    Map<String, ?> current = a.prefs.getAll();
                    for (String key : fields.keySet()) {
                        if (!SCHEMA.equals(key) && current.containsKey(key)) fields.put(key, current.get(key));
                    }
                    byte[] bytes = new JSONObject(fields).toString(2).getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = a.getContentResolver().openOutputStream(uri, "wt")) {
                        if (out == null) throw new IOException();
                        out.write(bytes);
                    }
                    a.runOnUiThread(() -> a.toast("Copia guardada."));
                } else {
                    Map<String, Object> values;
                    try (InputStream in = a.getContentResolver().openInputStream(uri)) {
                        if (in == null) throw new IOException();
                        values = read(in, fields);
                    }
                    a.runOnUiThread(() -> {
                        if (!a.isDestroyed() && !a.isFinishing()) confirm(a, values);
                    });
                }
            } catch (IOException | JSONException | RuntimeException error) {
                a.runOnUiThread(() -> a.toast(request == IMPORT
                        ? "Copia ilegible, incompatible o mayor de 64 KiB. Se conservan tus ajustes."
                        : "No se pudo guardar la copia. Revisa el espacio y los permisos."));
            }
        }, "D4vRAM-Updater-Backup").start();
    }

    // Rechazar claves repetidas, tipos convertibles y documentos anidados antes de tocar los ajustes.
    static Map<String, Object> read(InputStream input, Map<String, Object> fields) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = input.read(chunk)) != -1) {
            if (bytes.size() + n > LIMIT) throw new IOException();
            bytes.write(chunk, 0, n);
        }
        String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes.toByteArray())).toString();
        Map<String, Object> values = new LinkedHashMap<>();
        try (JsonReader json = new JsonReader(new StringReader(text))) {
            json.beginObject();
            while (json.hasNext()) {
                String key = json.nextName();
                if (!fields.containsKey(key) || values.containsKey(key)) throw new IOException();
                JsonToken type = json.peek();
                if (key.equals(SCHEMA) && type == JsonToken.NUMBER && json.nextString().equals("1")) {
                    values.put(SCHEMA, 1);
                } else if (key.equals("interval") && type == JsonToken.NUMBER) {
                    String hours = json.nextString();
                    if (!hours.matches("6|12|24")) throw new IOException();
                    values.put(key, Integer.parseInt(hours));
                } else if (key.equals("method") && type == JsonToken.STRING) {
                    String method = json.nextString();
                    if (!method.matches("auto|native|files|system")) throw new IOException();
                    values.put(key, method);
                } else if (key.startsWith("labels:") && type == JsonToken.STRING) {
                    String labels = json.nextString();
                    if (!Labels.valid(labels)) throw new IOException();
                    values.put(key, labels);
                } else if (fields.get(key) instanceof Boolean && type == JsonToken.BOOLEAN) {
                    values.put(key, json.nextBoolean());
                } else throw new IOException();
            }
            json.endObject();
            if (json.peek() != JsonToken.END_DOCUMENT) throw new IOException();
        }
        // Una copia anterior puede no tener método ni etiquetas o incluir menos apps que el catálogo actual.
        for (String key : fields.keySet()) {
            if (key.startsWith("notify:") || key.startsWith("labels:") || key.equals("method")) values.putIfAbsent(key, fields.get(key));
            if (!values.containsKey(key)) throw new IOException();
        }
        return values;
    }

    private static void confirm(MainActivity a, Map<String, Object> values) {
        String method = switch ((String) values.get("method")) {
            case "native" -> "Instalador nativo";
            case "files" -> "Files de Google";
            case "system" -> "Gestor del sistema";
            default -> "Automático";
        };
        int followed = 0;
        for (String key : values.keySet()) {
            if (key.startsWith("notify:") && Boolean.TRUE.equals(values.get(key))) followed++;
        }
        new AlertDialog.Builder(a).setTitle("Restaurar preferencias")
                .setMessage("Se reemplazarán los ajustes actuales.\n\n"
                        + "Tema " + ((boolean) values.get("light") ? "claro" : "oscuro")
                        + "\nComprobación cada " + values.get("interval") + " h"
                        + "\nMétodo · " + method
                        + "\nAvisos " + ((boolean) values.get("bell") ? "activos" : "desactivados")
                        + "\nApps seguidas · " + followed
                        + "\nDescargas " + ((boolean) values.get("wifi") ? "solo por Wi-Fi" : "por cualquier red")
                        + "\nVersiones " + ((boolean) values.get("flask") ? "estables y beta" : "estables"))
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Restaurar", (dialog, which) -> {
                    SharedPreferences.Editor editor = a.prefs.edit();
                    for (Map.Entry<String, Object> entry : values.entrySet()) {
                        String key = entry.getKey();
                        if (SCHEMA.equals(key)) continue;
                        Object value = entry.getValue();
                        if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                        else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                        else editor.putString(key, (String) value);
                    }
                    editor.apply();
                    Sync.schedule(a);
                    a.palette();
                    a.refreshPage();
                    a.toast("Preferencias restauradas.");
                }).show();
    }
}
