package com.dragonlr.bt3;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * DragonLR's Android launcher. The game and first-run ISO installer remain in GameActivity.
 * This screen deliberately uses platform widgets only: no extra Android dependencies.
 */
public final class LauncherActivity extends Activity {
    private static final int BG = Color.rgb(8, 13, 27);
    private static final int PANEL = Color.rgb(17, 27, 48);
    private static final int MUTED = Color.rgb(160, 174, 198);
    private static final int ACCENT = Color.rgb(255, 139, 46);
    private LinearLayout page;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        showHome();
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }

    private void base(String eyebrow, String heading, String description) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(18), dp(28), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setGravity(Gravity.CENTER);
        TextView logo = text("DRAGONLR", 31, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        logo.setLetterSpacing(0.12f);
        brand.addView(logo, new LinearLayout.LayoutParams(-1, -2));
        TextView sub = text("BUDOKAI TENKAICHI 3  •  ANDROID", 10, ACCENT, true);
        sub.setGravity(Gravity.CENTER);
        sub.setLetterSpacing(0.12f);
        brand.addView(sub, new LinearLayout.LayoutParams(-1, dp(22)));
        root.addView(brand, new LinearLayout.LayoutParams(-1, dp(66)));

        TextView tag = text(eyebrow, 10, ACCENT, true);
        tag.setGravity(Gravity.CENTER);
        tag.setLetterSpacing(0.15f);
        root.addView(tag, new LinearLayout.LayoutParams(-1, dp(25)));
        TextView title = text(heading, 23, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(38)));
        TextView desc = text(description, 12, MUTED, false);
        desc.setGravity(Gravity.CENTER);
        root.addView(desc, new LinearLayout.LayoutParams(-1, dp(38)));

        page = root;
        setContentView(scroll);
    }

    private void addAction(String title, String subtitle, String symbol, Runnable action, boolean primary) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(8), dp(16), dp(8));
        card.setBackground(shape(primary ? Color.rgb(45, 38, 39) : PANEL,
                primary ? ACCENT : Color.rgb(38, 53, 78), 13));
        card.setClickable(true);
        card.setFocusable(true);
        TextView icon = text(symbol, 23, primary ? ACCENT : Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        card.addView(icon, new LinearLayout.LayoutParams(dp(42), -1));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(title, 15, Color.WHITE, true);
        TextView detail = text(subtitle, 10, MUTED, false);
        labels.addView(name, new LinearLayout.LayoutParams(-1, -2));
        labels.addView(detail, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
        lp.leftMargin = dp(12);
        card.addView(labels, lp);
        TextView arrow = text("›", 27, primary ? ACCENT : MUTED, true);
        arrow.setGravity(Gravity.CENTER);
        card.addView(arrow, new LinearLayout.LayoutParams(dp(25), -1));
        card.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams row = new LinearLayout.LayoutParams(-1, dp(66));
        row.topMargin = dp(7);
        page.addView(card, row);
    }

    private void showHome() {
        base("MENÚ PRINCIPAL", "Tu juego, a tu manera",
                "Prepara tu instalación y administra tu experiencia.");
        addAction("JUGAR / PREPARAR JUEGO",
                "Abre el juego o inicia la selección de tu ISO si aún no está instalado.",
                "▶", this::launchGame, true);
        addAction("INSTALACIÓN",
                "Acceso al proceso actual de instalación de los datos.",
                "↓", this::launchGame, false);
        addAction("MODIFICACIONES",
                "Administra el contenido adicional de DragonLR.",
                "✦", this::showMods, false);
        addAction("CONFIGURACIÓN",
                "Preferencias y opciones del port para Android.",
                "⚙", this::showSettings, false);
        TextView footer = text("DRAGONLR  •  PORT ANDROID EN DESARROLLO", 9, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(30));
        fp.topMargin = dp(5);
        page.addView(footer, fp);
    }

    private void showMods() {
        base("CONTENIDO", "Modificaciones",
                "Los paquetes se integrarán después de establecer la base del launcher.");
        addInfo("Gestor de paquetes",
                "Aquí aparecerán los paquetes instalados, su descripción y su estado.");
        addInfo("Activación y conflictos",
                "Podrás activar o desactivar paquetes y revisar archivos que se superponen.");
        addAction("VOLVER AL MENÚ", "Regresar a DragonLR.", "‹", this::showHome, true);
    }

    private void showSettings() {
        base("PREFERENCIAS", "Configuración",
                "Este apartado será el centro de ajustes del port.");
        addInfo("Rendimiento",
                "Aquí se agruparán las opciones gráficas y los ajustes de rendimiento disponibles.");
        addInfo("Controles",
                "Aquí se configurarán la disposición y la visibilidad de los controles táctiles.");
        addInfo("Almacenamiento",
                "Aquí se mostrará el estado de la instalación y el espacio utilizado.");
        addAction("VOLVER AL MENÚ", "Regresar a DragonLR.", "‹", this::showHome, true);
    }

    private void addInfo(String title, String detail) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        card.setBackground(shape(PANEL, Color.rgb(38, 53, 78), 13));
        card.addView(text(title, 14, Color.WHITE, true));
        TextView body = text(detail, 11, MUTED, false);
        body.setPadding(0, dp(4), 0, 0);
        card.addView(body);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        page.addView(card, lp);
    }

    private void launchGame() {
        startActivity(new Intent(this, GameActivity.class));
    }

    @Override
    public void onBackPressed() {
        showHome();
    }
}
