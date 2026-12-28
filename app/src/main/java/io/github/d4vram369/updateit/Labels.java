package io.github.d4vram369.updateit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Etiquetas públicas de cada app, como «Activa · En pausa». Las publica el administrador y las leen todos. */
final class Labels {
    static final String[] ALL = {"Activa", "Vieja", "Mantenimiento inactivo", "En pausa",
            "Experimental", "Solo correcciones", "Reemplazada", "Archivada"};
    // Mismo orden que ALL. Los README explican lo mismo: si cambias un texto, cámbialo también allí.
    static final String[] MEANINGS = {
            "Sigo trabajando en ella. Puedes esperar mejoras y correcciones.",
            "Es un proyecto antiguo. Puede ir peor en versiones recientes de Android.",
            "No la estoy manteniendo. Si algo falla, puede que no se arregle.",
            "El desarrollo está parado por ahora. Puedes usarla, pero las novedades tardarán.",
            "Está en pruebas. Puede fallar o cambiar bastante entre versiones.",
            "Arreglo errores, sin añadir funciones. Lo que ves es lo que seguirá habiendo.",
            "Otra app ocupa su lugar. Te conviene pasar a la nueva.",
            "El proyecto está cerrado. No habrá más versiones."};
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
