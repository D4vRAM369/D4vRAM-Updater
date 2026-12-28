package io.github.d4vram369.updateit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Etiquetas personales de cada app. Solo se guardan en este dispositivo, como «Activa · En pausa». */
final class Labels {
    static final String[] ALL = {"Activa", "Vieja", "Mantenimiento inactivo", "En pausa",
            "Experimental", "Solo correcciones", "Reemplazada", "Archivada"};
    private static final String SEPARATOR = " · ";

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

    // Una copia editada a mano no puede introducir textos desconocidos, repetidos ni desordenados.
    static boolean valid(String saved) {
        return join(chosen(saved)).equals(saved);
    }
}
