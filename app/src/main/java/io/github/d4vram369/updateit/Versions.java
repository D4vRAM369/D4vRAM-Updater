package io.github.d4vram369.updateit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only a UI hint. The installer checks the manifest versionCode before handoff. */
final class Versions {
    private static final Pattern TAG = Pattern.compile(
        "(?i)^v?([0-9]{1,9}(?:[.][0-9]{1,9}){0,7})(?:[-.]?(alpha|beta|rc)[.-]?([0-9]{0,8}))?$");

    static boolean isPrerelease(String tag) {
        Matcher match = TAG.matcher(tag.trim());
        return match.matches() && match.group(2) != null;
    }

    static Integer compare(String left, String right) {
        Matcher a = TAG.matcher(left.trim()), b = TAG.matcher(right.trim());
        if (!a.matches() || !b.matches()) return null;
        String[] x = a.group(1).split("[.]"), y = b.group(1).split("[.]");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int diff = Integer.compare(i < x.length ? Integer.parseInt(x[i]) : 0,
                                       i < y.length ? Integer.parseInt(y[i]) : 0);
            if (diff != 0) return diff;
        }
        return Integer.compare(stage(a), stage(b));
    }

    private static int stage(Matcher tag) {
        if (tag.group(2) == null) return Integer.MAX_VALUE;
        int rank = switch (tag.group(2).toLowerCase(java.util.Locale.ROOT)) {
            case "alpha" -> 0;
            case "beta" -> 1;
            default -> 2;
        };
        return rank * 100000000 + Integer.parseInt("0" + tag.group(3));
    }
}
