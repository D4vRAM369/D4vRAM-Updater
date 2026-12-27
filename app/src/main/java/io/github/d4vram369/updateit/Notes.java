package io.github.d4vram369.updateit;

/** Keep release text inert and leave the original formatting available on GitHub. */
final class Notes {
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
