package io.github.d4vram369.updateit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Etiquetas públicas de cada app, como «Activa · En pausa». Las publica el administrador y las leen todos. */
final class Labels {
    static final String[] ALL = {"Activa", "Vieja", "Mantenimiento inactivo", "En pausa",
            "Experimental", "Solo correcciones", "Reemplazada", "Archivada"};
    static final String SEPARATOR = " · ";

    private Labels() {}

    static String join(boolean[] chosen) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < ALL.length; i++) if (chosen[i]) names.add(ALL[i]);
        return String.join(SEPARATOR, names);
    }

    static boolean[] chosen(String saved) {
        List<String> names = Arrays.asList(saved.split(SEPARATOR));
        boolean[] result = new boolean[ALL.length];
        for (int i = 0; i < ALL.length; i++) result[i] = names.contains(ALL[i]);
        return result;
    }

    // Descarta textos desconocidos o repetidos y fija el orden. Una versión futura podrá añadir etiquetas.
    static String clean(String saved) {
        return join(chosen(saved));
    }
}
