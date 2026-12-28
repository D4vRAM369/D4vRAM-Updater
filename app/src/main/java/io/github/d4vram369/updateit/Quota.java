package io.github.d4vram369.updateit;

/** Limita las comprobaciones manuales para no saturar GitHub. Guarda la hora de cada una. */
final class Quota {
    static final int MAX = 4;
    private static final long WINDOW = 24 * 3_600_000L;

    private Quota() {}

    private static long[] recent(String log, long now) {
        return java.util.Arrays.stream(log.split(",")).filter(t -> t.matches("\\d{1,15}"))
                .mapToLong(Long::parseLong).filter(t -> t > now - WINDOW).sorted().toArray();
    }

    static int left(String log, long now) {
        return Math.max(0, MAX - recent(log, now).length);
    }

    static String use(String log, long now) {
        StringBuilder kept = new StringBuilder();
        for (long time : recent(log, now)) kept.append(time).append(',');
        return kept.append(now).toString();
    }

    /** Momento en que se libera la comprobación más antigua. */
    static long next(String log) {
        return recent(log, 0)[0] + WINDOW;
    }
}
