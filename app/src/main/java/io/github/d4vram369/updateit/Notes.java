package io.github.d4vram369.updateit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Prepara las notas que GitHub entrega convertidas a HTML. El texto plano queda para datos antiguos. */
final class Notes {
    private static final Pattern HEADING = Pattern.compile("(?s)<h([1-6])[^>]*>(.*?)</h\\1>");
    // El enlace que da GitHub caduca a los cinco minutos. El identificador permite usar el permanente.
    private static final Pattern PHOTO = Pattern.compile(
            "https://private-user-images\\.githubusercontent\\.com/\\d+/\\d+-([0-9a-f-]{36})\\.[^\"]*");

    static String html(String body) {
        String clean = PHOTO.matcher(body).replaceAll("https://github.com/user-attachments/assets/$1");
        int esStart = -1, esEnd = -1, enStart = -1;
        for (Matcher m = HEADING.matcher(clean); m.find(); ) {
            String name = m.group(2).replaceAll("<[^>]*>|[^\\p{L} ]", "").trim();
            if (esStart < 0 && name.equalsIgnoreCase("Español")) {
                esStart = m.start();
                esEnd = m.end();
            } else if (enStart < 0 && name.equalsIgnoreCase("English")) enStart = m.start();
        }
        if (esStart < 0 || enStart < 0) return clean;
        return enStart < esStart ? clean.substring(0, enStart) + clean.substring(esEnd)
                : clean.substring(0, esStart) + clean.substring(esEnd, enStart);
    }

    static String plain(String body) {
        StringBuilder out = new StringBuilder();
        boolean spanish = false;
        for (String line : body.split("\n")) {
            String clean = line.trim().replaceFirst("^#{1,6} +", "");
            if (clean.equalsIgnoreCase("Español")) {
                spanish = true;
                continue;
            }
            if (spanish && clean.equalsIgnoreCase("English")) break;
            clean = clean.replace("**", "").replaceFirst("^[-*] +", "• ")
                .replaceAll("\\[([^\\]\\n]{1,256})\\]\\(https?://[^)\\s]+\\)", "$1");
            out.append(clean).append('\n');
        }
        return out.toString().trim();
    }
}
