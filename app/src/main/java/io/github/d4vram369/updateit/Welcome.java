package io.github.d4vram369.updateit;

import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Presentación de la primera apertura. También se abre desde Ajustes. */
final class Welcome {
    private static final int[] ICONS = {R.drawable.updateit, R.drawable.ic_download, R.drawable.ic_heart, R.drawable.ic_bell, R.drawable.ic_git};
    private static final String[] TITLES = {"Las apps de D4vRAM, al día", "Instala y actualiza",
            "Etiquetas de estado", "¿Quieres que te avise?", "Solo aplicaciones Android"};
    private static final String[] TEXTS = {
            "Aquí tienes mis aplicaciones Android en un solo sitio. La lista te dice cuáles tienes, "
                    + "cuáles han cambiado y qué trae cada versión. No necesitas cuenta.",
            "Toca la descarga de una app. Se comprueba que el archivo sea el original y después Android te pide "
                    + "confirmar.\n\nLa primera vez tendrás que permitir que D4vRAM-Updater instale aplicaciones.\n\n"
                    + "Las versiones beta están ocultas. Para verlas, activa «Versiones beta» en Ajustes. "
                    + "Es el caso de Sinapsis, que de momento solo tiene betas.",
            "Algunas apps llevan una etiqueta, como «Activa», «En pausa» o «Experimental». "
                    + "Las pongo yo, D4vRAM, para contarte en qué punto está cada proyecto.\n\n"
                    + "Son iguales para todo el mundo y se renuevan en cada comprobación.",
            "Una vez al día se busca si hay novedades, también con la app cerrada. Puedes recibir un aviso cuando:\n\n"
                    + "•  publique una app nueva\n•  salga una versión nueva\n•  cambie la etiqueta de una app\n\n"
                    + "Puedes cambiarlo en Ajustes, o app por app en su ficha.",
            "Esta lista solo incluye mis proyectos para Android. Los programas de escritorio, extensiones, "
                    + "scripts y todo lo demás que publico están en mi GitHub."};
    static final int STEPS = TITLES.length;
    private static final int LABELS = 2, ALERTS = 3;

    private Welcome() {}

    static void show(MainActivity a, int step) {
        LinearLayout box = a.box(false);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        a.pad(box, 8, 36);
        box.addView(a.image(ICONS[step], 96, step == 0 ? 0 : a.lavender));
        TextView title = a.text(TITLES[step], 25, a.ink, true);
        title.setGravity(Gravity.CENTER);
        title.setAccessibilityHeading(true);
        a.pad(title, 0, 22);
        box.addView(title, -1, -2);
        TextView text = a.text(TEXTS[step], 16, a.ink, false);
        text.setLineSpacing(a.dp(5), 1);
        box.addView(text, -1, -2);
        a.body.addView(box, -1, -2);
        if (step == LABELS)
            a.entry(a.card(), R.drawable.ic_apps, "Qué significa cada etiqueta", "", a::labelGuide);
        if (step == STEPS - 1)
            a.entry(a.card(), R.drawable.ic_git, "Ver todos mis proyectos", "github.com/D4vRAM369",
                    () -> a.open("https://github.com/D4vRAM369?tab=repositories"));
        TextView count = a.text((step + 1) + " de " + STEPS, 13, a.muted, false);
        count.setGravity(Gravity.CENTER);
        a.pad(count, 0, 18);
        a.body.addView(count, -1, -2);
        if (step == ALERTS) {
            a.body.addView(a.primary("Sí, avísame", () -> a.alerts(true)));
            TextView later = a.text("Ahora no", 15, a.lavender, true);
            later.setGravity(Gravity.CENTER);
            later.setMinHeight(a.dp(48));
            a.click(later, () -> a.alerts(false));
            a.body.addView(later, -1, -2);
            return;
        }
        a.body.addView(a.primary(step == STEPS - 1 ? "Ver las aplicaciones" : "Siguiente", () -> a.welcome(step + 1)));
    }
}
