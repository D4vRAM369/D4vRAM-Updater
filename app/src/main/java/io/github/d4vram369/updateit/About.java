package io.github.d4vram369.updateit;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class About {
    private static final String GITHUB = "https://github.com/D4vRAM369";
    private static final String COFFEE = "https://www.buymeacoffee.com/D4vRAM369";

    private About() {}

    static void show(MainActivity a) {
        LinearLayout profile = a.box(false);
        profile.setGravity(Gravity.CENTER_HORIZONTAL);
        a.pad(profile, 0, 10);
        profile.addView(a.image(R.drawable.avatar, 84, 0));
        TextView name = a.text("D4vRAM", 23, a.ink, true);
        a.pad(name, 0, 6);
        profile.addView(name,-2,-2);
        profile.addView(a.text("Android · Python · Linux", 13, a.muted, false),-2,-2);
        a.body.addView(profile);
        a.paragraph("Soy autodidacta y aprendo recurriendo a la práctica con IA. Cuando algo me complica el día, "
                + "suelo acabar creando un script o una app. Comparto lo que construyo en GitHub.");

        a.section("Contacto y proyectos");
        LinearLayout contact = a.card();
        a.entry(contact, R.drawable.ic_git, "GitHub · D4vRAM369", "", () -> a.open(GITHUB));
        a.entry(contact, R.drawable.ic_dev, "Repositorio de UpdateIt-D4vRAM", "",
                () -> a.open(GITHUB + "/D4vRAM-UpdateIt"));
        a.entry(contact, R.drawable.ic_send, "Telegram · @D4vRAM369", "",
                () -> a.open("https://t.me/D4vRAM369"));

        a.section("Apoya mi trabajo");
        LinearLayout support = a.card();
        a.entry(support, R.drawable.ic_cup, "Buy Me a Coffee", "", () -> a.open(COFFEE));
        a.entry(support, R.drawable.ic_heart, "Ko-fi", "", () -> a.open("https://ko-fi.com/d4vram369"));

        a.section("Donar con criptomonedas");
        LinearLayout coins = a.card();
        a.entry(coins, R.drawable.ic_dev, "¿Cómo donar o comprar criptomonedas?", "", () -> a.go(6));
        // Las direcciones públicas quedan fuera de la configuración y del backup.
        coin(a, coins, R.drawable.coin_btc, "BTC", "Bitcoin",
                "bc1pfkhac9lr0s5hzkqzl8ttqp7h52lrzanzjkdjpnkvmh07y0zxgucshq95ea");
        coin(a, coins, R.drawable.coin_sol, "SOL", "Solana",
                "CsggDz7S2FFfHW9hTGfMvHRJYQzv6GcAZXy5148CpqwB");
        coin(a, coins, R.drawable.coin_eth, "ETH", "Ethereum Mainnet",
                "0x94A0aD5b63d21ac800E4d8D1B8820083401Cd355");
        a.paragraph("Direcciones públicas reales. Comprueba la red y la dirección completa antes de enviar.");
    }

    private static void coin(MainActivity a, LinearLayout parent, int icon, String symbol,
                             String network, String address) {
        LinearLayout row = a.box(true);
        a.pad(row, 0, 12);
        ImageView logo = a.image(icon, 30, 0);
        logo.setClipToOutline(false);
        row.addView(logo);
        LinearLayout details = a.box(false);
        a.pad(details, 10, 0);
        details.addView(a.text(symbol + " · " + network, 15, a.ink, true));
        TextView value = a.text(address, 12, a.muted, false);
        value.setTypeface(Typeface.MONOSPACE);
        value.setTextDirection(View.TEXT_DIRECTION_LTR);
        value.setTextIsSelectable(true);
        a.pad(value, 0, 4);
        details.addView(value);
        a.stretch(row, details);
        String label = "Copiar dirección de " + symbol;
        ImageView copy = a.image(R.drawable.ic_copy, 48, a.mint);
        copy.setContentDescription(label);
        a.click(copy, () -> {
            ClipboardManager clipboard = a.getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText(label, address));
            // Desde Android 13 el sistema ya muestra su propia confirmación al copiar.
            if (Build.VERSION.SDK_INT < 33) a.toast("Dirección copiada · " + symbol);
        });
        row.addView(copy);
        parent.addView(row);
    }

    static void guide(MainActivity a) {
        a.body.addView(a.text("¿Cómo donar o comprar criptomonedas?", 23, a.ink, true));
        a.paragraph("Donar es opcional. Si prefieres evitar las criptomonedas, puedes usar Ko-fi o Buy Me a Coffee.");

        a.section("1. Elige una cartera");
        a.paragraph("Una cartera te permite gestionar y enviar tus monedas. Descárgala desde su página oficial.");
        LinearLayout wallets = a.card();
        a.entry(wallets, R.drawable.ic_wallet, "Cake Wallet", "Bitcoin · BTC",
                () -> a.open("https://cakewallet.com/"));
        a.entry(wallets, R.drawable.ic_wallet, "Phantom", "Solana · SOL",
                () -> a.open("https://phantom.com/download"));
        a.entry(wallets, R.drawable.ic_wallet, "MetaMask", "Ethereum · ETH",
                () -> a.open("https://metamask.io/download/"));

        a.section("2. Si necesitas comprar");
        a.paragraph("Comprueba que el proveedor esté autorizado en tu país y permita retirar a la red elegida. "
                + "En «Comprar», elige moneda e importe. Revisa el cambio, las comisiones y el mínimo de retirada "
                + "antes de aceptar. El precio puede variar y puedes perder dinero.");
        a.section("3. Copia la dirección");
        a.paragraph("En About Dev, pulsa el icono de copia junto a la moneda. En tu cartera, elige «Enviar» "
                + "y pega la dirección. Usa BTC en Bitcoin, SOL en Solana o ETH en Ethereum Mainnet. "
                + "Si la red o el formato de dirección no son compatibles, detente.");
        a.section("4. Revisa antes de enviar");
        a.paragraph("Compara la dirección completa con la publicada en mi perfil de Buy Me a Coffee. "
                + "Comprueba importe y coste de red. En donaciones pequeñas, especialmente con ETH, "
                + "la comisión podría superar la donación. Solo confirma si todo coincide.");
        LinearLayout safety = a.card();
        TextView warning = a.text("Los envíos confirmados suelen ser irreversibles. Nunca compartas claves "
                + "privadas ni palabras de recuperación. UpdateIt-D4vRAM nunca te las pedirá.", 15, a.ink, false);
        a.pad(warning, 0, 10);
        safety.addView(warning);
        a.entry(safety, R.drawable.ic_cup, "Contrastar direcciones", "", () -> a.open(COFFEE));
        a.entry(safety, R.drawable.ic_check, "Seguridad de la cartera", "",
                () -> a.open("https://ethereum.org/es/security/"));
        TextView back = a.primary("Volver a About Dev", () -> a.go(3));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = a.dp(14);
        a.body.addView(back, params);
    }
}
