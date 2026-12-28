package io.github.d4vram369.updateit;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** La caché se guarda aparte para que el backup nunca incluya respuestas de red. */
public final class Sync {
    private static final String OWNER = "D4vRAM369";
    private static final String CHANNEL = "releases";
    private static final int JOB_ID = 369;
    private static final int PAGE_SIZE = 50;
    private static final long FRESH_MS = TimeUnit.MINUTES.toMillis(30);
    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private Sync() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("prefs", Context.MODE_PRIVATE);
    }

    private static SharedPreferences cache(Context c) {
        return c.getSharedPreferences("sync", Context.MODE_PRIVATE);
    }

    public static long lastCheck(Context c) {
        return cache(c).getLong("last", 0);
    }

    public static String status(Context c, String repo) {
        SharedPreferences store = cache(c);
        long retry = store.getLong("retry", 0);
        if (retry > System.currentTimeMillis()) {
            return "Límite de GitHub · reintentar a las " + DateFormat.format("HH:mm", retry);
        }
        return store.getString("error:" + repo, "");
    }

    static String labels(Context c, String repo) {
        return cache(c).getString("labels:" + repo, "");
    }

    static void storeLabels(Context c, JSONObject all) {
        SharedPreferences store = cache(c);
        SharedPreferences.Editor edit = store.edit();
        for (String key : store.getAll().keySet()) if (key.startsWith("labels:")) edit.remove(key);
        for (java.util.Iterator<String> repos = all.keys(); repos.hasNext(); ) {
            String repo = repos.next();
            JSONArray values = all.optJSONArray(repo);
            if (values == null) continue;
            List<String> names = new ArrayList<>();
            for (int i = 0; i < values.length(); i++) names.add(values.optString(i));
            edit.putString("labels:" + repo, Labels.clean(String.join(Labels.SEPARATOR, names)));
        }
        edit.apply();
    }

    // Un fallo aquí conserva las etiquetas anteriores y no impide comprobar versiones.
    private static void syncLabels(Context c) {
        HttpURLConnection conn = null;
        try {
            conn = Publisher.enabled(c) ? Publisher.labels(c)
                    : connect("https://raw.githubusercontent.com/" + Publisher.REPO + "/main/labels.json", null);
            if (conn.getResponseCode() == 200)
                storeLabels(c, new JSONObject(read(conn.getInputStream(), 64 * 1024)));
        } catch (IOException | JSONException | java.security.GeneralSecurityException | RuntimeException failure) {
            // Se volverá a intentar en la siguiente comprobación.
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    static boolean onlyBeta(Context c, String repo) {
        return cached(cache(c), repo).length() > 0 && releases(c, repo).length() == 0;
    }

    private static JSONArray cached(SharedPreferences store, String repo) {
        try {
            return new JSONArray(store.getString("data:" + repo, "[]"));
        } catch (JSONException invalid) {
            return new JSONArray();
        }
    }

    public static JSONArray releases(Context c, String repo) {
        JSONArray all = cached(cache(c), repo);
        if (prefs(c).getBoolean("flask", false)) return all;
        JSONArray stable = new JSONArray();
        for (int i = 0; i < all.length(); i++) {
            JSONObject item = all.optJSONObject(i);
            if (item != null && !item.optBoolean("beta")) stable.put(item);
        }
        return stable;
    }

    public static void schedule(Context c) {
        int hours = prefs(c).getInt("interval", 12);
        long period = TimeUnit.HOURS.toMillis(hours == 6 || hours == 24 ? hours : 12);
        JobScheduler scheduler = c.getSystemService(JobScheduler.class);
        JobInfo previous = scheduler.getPendingJob(JOB_ID);
        // Reprogramar en cada apertura desplazaría continuamente el plazo.
        if (previous != null && previous.getIntervalMillis() == period) return;
        scheduler.schedule(new JobInfo.Builder(JOB_ID, new ComponentName(c, SyncJob.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .setPeriodic(period)
                .build());
    }

    public static Future<?> refresh(Context context, boolean force, Runnable onDone) {
        Context c = context.getApplicationContext();
        return WORKER.submit(() -> {
            try {
                sync(c, force);
            } finally {
                if (onDone != null) new Handler(Looper.getMainLooper()).post(onDone);
            }
        });
    }

    private static void sync(Context c, boolean force) {
        SharedPreferences store = cache(c);
        long now = System.currentTimeMillis();
        if (now < store.getLong("retry", 0)) return;
        long lastAttempt = store.getLong("attempt", 0);
        long cooldown = lastAttempt > lastCheck(c) ? TimeUnit.MINUTES.toMillis(2) : FRESH_MS;
        if (!force && now - lastAttempt < cooldown) return;
        JSONArray apps;
        try (InputStream stream = c.getAssets().open("catalog.json")) {
            apps = new JSONArray(read(stream, 128 * 1024));
        } catch (IOException | JSONException invalidCatalog) {
            return;
        }
        syncLabels(c);
        boolean complete = true;
        for (int i = 0; i < apps.length(); i++) {
            if (Thread.currentThread().isInterrupted()) return;
            JSONObject app = apps.optJSONObject(i);
            String repo = app.optString("repo");
            try {
                JSONArray previous = cached(store, repo);
                String etag = previous.length() > 0 ? store.getString("etagHtml:" + repo, null) : null;
                List<JSONObject> history = new ArrayList<>();
                String firstTag = null;
                boolean changed = true;
                for (int page = 1; ; page++) {
                    if (Thread.currentThread().isInterrupted()) return;
                    String address = "https://api.github.com/repos/" + OWNER + "/" + repo
                            + "/releases?per_page=" + PAGE_SIZE + "&page=" + page;
                    HttpURLConnection connection = connect(address, page == 1 ? etag : null);
                    connection.setRequestProperty("Accept", "application/vnd.github.full+json");
                    try {
                        int code = connection.getResponseCode();
                        if (code == 304 && etag != null) {
                            changed = false;
                            break;
                        }
                        if (code == 403 || code == 429) {
                            long wait = Math.max(60, connection.getHeaderFieldLong("Retry-After", 0));
                            long retry = System.currentTimeMillis() + 1000L * wait;
                            if ("0".equals(connection.getHeaderField("X-RateLimit-Remaining"))) {
                                retry = Math.max(retry, connection.getHeaderFieldLong("X-RateLimit-Reset", 0) * 1000L);
                            }
                            store.edit().putLong("retry", retry).apply();
                            return;
                        }
                        if (code != 200) throw new IOException();
                        JSONArray raw = new JSONArray(read(connection.getInputStream(), 6 * 1024 * 1024));
                        for (int j = 0; j < raw.length(); j++) {
                            JSONObject release = raw.getJSONObject(j);
                            if (!release.optBoolean("draft")) history.add(normalize(repo, release));
                        }
                        if (raw.length() < PAGE_SIZE) {
                            // El ETag de la página 1 no garantiza que las demás sigan intactas.
                            if (page == 1) firstTag = connection.getHeaderField("ETag");
                            break;
                        }
                    } finally {
                        connection.disconnect();
                    }
                }
                if (Thread.currentThread().isInterrupted()) return;
                SharedPreferences.Editor edit = store.edit().remove("error:" + repo);
                if (changed) {
                    history.sort((a, b) -> b.optString("published").compareTo(a.optString("published")));
                    if (store.contains("data:" + repo)) notifyNew(c, app, previous, history);
                    edit.putString("data:" + repo, new JSONArray(history).toString())
                            .putString("etagHtml:" + repo, firstTag);
                }
                edit.putLong("success:" + repo, System.currentTimeMillis()).apply();
            } catch (IOException | JSONException failure) {
                if (Thread.currentThread().isInterrupted()) return;
                complete = false;
                store.edit().putString("error:" + repo, "No se pudo consultar GitHub").apply();
            }
        }
        if (Thread.currentThread().isInterrupted()) return;
        SharedPreferences.Editor edit = store.edit().putLong("attempt", System.currentTimeMillis());
        if (complete) edit.putLong("last", System.currentTimeMillis());
        edit.apply();
    }

    static HttpURLConnection connect(String address, String etag) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(12000);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestProperty("User-Agent", "D4vRAM-Updater");
        if (etag != null) conn.setRequestProperty("If-None-Match", etag);
        return conn;
    }

    static String read(InputStream input, int limit) throws IOException {
        try (InputStream stream = input; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = stream.read(buffer)) != -1) {
                if (out.size() + count > limit || Thread.currentThread().isInterrupted()) throw new IOException();
                out.write(buffer, 0, count);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    static JSONObject normalize(String repo, JSONObject raw) throws JSONException {
        String base = "https://github.com/" + OWNER + "/" + repo + "/releases/";
        JSONArray assets = raw.getJSONArray("assets");
        JSONObject apk = null;
        int count = 0, universal = 0;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject file = assets.getJSONObject(i);
            String name = file.optString("name").toLowerCase(Locale.ROOT);
            if (!name.endsWith(".apk") || name.contains("debug")
                    || !file.optString("browser_download_url").startsWith(base + "download/")) continue;
            count++;
            if (name.contains("universal")) {
                apk = file;
                universal++;
            } else if (count == 1) apk = file;
        }
        // Una variante dudosa queda visible, pero nunca se selecciona al azar.
        if (count > 1 && universal != 1) apk = null;
        String tag = raw.getString("tag_name");
        // Algunos proyectos publican una beta como lanzamiento estable en GitHub.
        boolean beta = raw.optBoolean("prerelease") || Versions.isPrerelease(tag);
        String published = raw.getString("published_at");
        String page = raw.optString("html_url");
        return new JSONObject().put("id", raw.getLong("id"))
                .put("tag", tag)
                .put("published", published)
                .put("date", published.substring(0, Math.min(10, published.length())))
                .put("beta", beta)
                .put("html", raw.isNull("body_html") ? "" : raw.optString("body_html"))
                .put("page", page.startsWith(base) ? page : base)
                .put("url", apk == null ? "" : apk.getString("browser_download_url"))
                .put("size", apk == null ? 0 : apk.optLong("size"));
    }

    private static void notifyNew(Context c, JSONObject app, JSONArray previous, List<JSONObject> current) {
        String repo = app.optString("repo");
        SharedPreferences options = prefs(c);
        if (!options.getBoolean("bell", true) || !options.getBoolean("notify:" + repo, true)) return;
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;
        Set<Long> known = new HashSet<>();
        for (int i = 0; i < previous.length(); i++) known.add(previous.optJSONObject(i).optLong("id"));
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        if (!manager.areNotificationsEnabled()) return;
        for (JSONObject item : current) {
            if (!known.add(item.optLong("id"))) continue;
            if (item.optBoolean("beta") && !options.getBoolean("flask", false)) continue;
            manager.createNotificationChannel(new NotificationChannel(CHANNEL,
                    "Nuevas versiones", NotificationManager.IMPORTANCE_DEFAULT));
            Intent intent = new Intent(c, MainActivity.class).putExtra("repo", repo)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent detail = PendingIntent.getActivity(c, repo.hashCode(), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            String title = app.optString("name") + " · " + item.optString("tag");
            Notification.Builder builder = new Notification.Builder(c, CHANNEL)
                    .setSmallIcon(R.drawable.ic_bell)
                    .setContentIntent(detail)
                    .setAutoCancel(true)
                    .setGroup(CHANNEL);
            manager.notify(repo + ":" + item.optLong("id"), 1, builder.setContentTitle(title)
                    .setContentText("Ver cambios en GitHub Releases").build());
            manager.notify(2, builder.setGroupSummary(true).setOnlyAlertOnce(true)
                    .setContentTitle("Nuevas versiones disponibles").setContentText(title).build());
        }
    }
}
