package io.github.d4vram369.updateit;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;

abstract class Screen extends Activity {
    SharedPreferences prefs;
    LinearLayout body;
    int bg, panel, ink, muted, mint, lavender, soft;
    static final int AQUA = 0xff80efd1, DARK = 0xff102825;

    void palette() {
        boolean light = prefs.getBoolean("light", false);
        bg = light ? 0xfff7f6fd : 0xff11111c;
        panel = light ? Color.WHITE : 0xff1d1d2b;
        ink = light ? 0xff1b1929 : 0xfff7f6ff;
        muted = light ? 0xff606074 : 0xffaaaabe;
        mint = light ? 0xff006b57 : 0xff78ebcb;
        lavender = light ? 0xff6640a5 : 0xffc5afff;
        soft = light ? 0xffe7defc : 0xff383053;
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(panel);
        getWindow().getDecorView().setSystemUiVisibility(light ?
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0);
    }

    int dp(int size) { return Math.round(size * getResources().getDisplayMetrics().density); }
    void pad(View v, int x, int y) { v.setPadding(dp(x),dp(y),dp(x),dp(y)); }
    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radius));
        d.setColor(color);
        return d;
    }
    void click(View v, Runnable action) {
        v.setOnClickListener(ignored -> action.run());
        v.setFocusable(true);
        v.setForeground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x3378cbb5),
            null, shape(Color.WHITE, 16)));
    }
    LinearLayout box(boolean horizontal) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        l.setGravity(horizontal ? Gravity.CENTER_VERTICAL : Gravity.START);
        return l;
    }
    LinearLayout card() {
        LinearLayout l = box(false);
        l.setBackground(shape(panel,21));
        pad(l,14,4);
        body.addView(l);
        return l;
    }
    void stretch(LinearLayout parent, View v) {
        parent.addView(v, new LinearLayout.LayoutParams(0,-2,1));
    }
    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setLineSpacing(dp(2),1);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    void section(String value) {
        TextView h = text(value,14,lavender,true);
        h.setPadding(0,dp(20),0,dp(9));
        h.setAccessibilityHeading(true);
        body.addView(h);
    }
    void paragraph(String value) {
        TextView p = text(value,15,ink,false);
        p.setTextIsSelectable(true);
        pad(p,1,10);
        body.addView(p);
    }
    ImageView image(int res, int size, int tint) {
        ImageView i = new ImageView(this);
        i.setImageResource(res);
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        i.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));
        if (tint!=0) {
            i.setColorFilter(tint);
            pad(i,10,10);
        } else {
            i.setBackground(shape(panel,size/3));
            i.setClipToOutline(true);
        }
        return i;
    }
    ImageView tool(int res, String name, Runnable action) {
        ImageView i = image(res,46,ink);
        i.setContentDescription(name);
        i.setBackground(shape(panel,24));
        click(i,action);
        ((LinearLayout.LayoutParams)i.getLayoutParams()).leftMargin=dp(6);
        return i;
    }
    TextView primary(String name, Runnable action) {
        TextView t = text(name,15,DARK,true);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(48));
        pad(t,16,10);
        t.setBackground(shape(AQUA,16));
        click(t,action);
        return t;
    }
    LinearLayout entry(LinearLayout parent, int icon, String name, String sub, Runnable action) {
        LinearLayout l = box(true);
        pad(l,0,12);
        if (icon!=0) {
            ImageView i=image(icon,41,lavender);
            i.setBackground(shape(soft,14));
            l.addView(i);
        }
        LinearLayout words=box(false);
        pad(words,10,0);
        words.addView(text(name,15,ink,true));
        if (!sub.isEmpty()) {
            TextView subtitle=text(sub,13,muted,false);
            subtitle.setPadding(0,dp(4),0,0);
            words.addView(subtitle);
        }
        stretch(l,words);
        if (action!=null) {
            click(l,action);
            l.addView(image(R.drawable.ic_next,38,muted));
        }
        parent.addView(l);
        return l;
    }
    void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url))); }
        catch (android.content.ActivityNotFoundException ex) { toast("No hay navegador disponible"); }
    }
    void toast(String message) { Toast.makeText(this,message,Toast.LENGTH_LONG).show(); }
}
