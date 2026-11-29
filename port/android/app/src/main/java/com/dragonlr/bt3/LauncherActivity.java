package com.dragonlr.bt3;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class LauncherActivity extends Activity {
    private static final int NORMAL_COLOR = Color.WHITE;
    private static final int HIGHLIGHT_COLOR = Color.rgb(255, 207, 80);
    private static final int DISABLED_COLOR = Color.rgb(195, 195, 195);
    private static final long TRANSITION_OUT_DURATION = 220;
    private static final long TRANSITION_IN_DURATION = 260;

    private TextView highlightedOption;
    private FrameLayout currentMenuRoot;
    private LinearLayout currentMenuColumn;
    private Typeface launcherTypeface;
    private boolean transitioning;
    private int menuScreen = 0;
    private int activePanel = 0;
    private FrameLayout activeSidePanel;

    private void applyImmersiveMode() {
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(params);
        }
    }

    private TextView createMenuOption(String label) {
        TextView option = new TextView(this);
        option.setText(label);
        option.setTextColor(NORMAL_COLOR);
        option.setTextSize(15);
        option.setTypeface(launcherTypeface);
        option.setLetterSpacing(0.035f);
        option.setGravity(Gravity.CENTER_VERTICAL);
        option.setPadding(dp(2), dp(6), dp(12), dp(6));
        option.setBackgroundColor(Color.TRANSPARENT);
        option.setMinHeight(dp(40));
        option.setFocusable(true);
        option.setClickable(false);
        return option;
    }

    private FrameLayout createMenuRoot(boolean showBack) {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Color.BLACK);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.TOP);
        column.setPadding(dp(38), dp(96), dp(20), 0);
        FrameLayout.LayoutParams columnParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.START | Gravity.CENTER_VERTICAL);
        frame.addView(column, columnParams);
        currentMenuColumn = column;
        attachMenuInput(column);

        if (showBack) {
            TextView back = new TextView(this);
            back.setText("‹  VOLVER");
            back.setTextColor(Color.WHITE);
            back.setTextSize(13);
            back.setTypeface(launcherTypeface);
            back.setLetterSpacing(0.025f);
            back.setGravity(Gravity.CENTER);
            back.setPadding(dp(10), dp(5), dp(14), dp(5));
            back.setMinHeight(dp(38));
            back.setBackgroundColor(Color.TRANSPARENT);
            back.setClickable(true);
            back.setFocusable(true);
            back.setOnClickListener(v -> navigateBack());
            FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START);
            backParams.leftMargin = dp(12);
            backParams.topMargin = dp(8);
            frame.addView(back, backParams);
        }
        return frame;
    }

    private void addMenuOption(LinearLayout column, String label, boolean enabled) {
        TextView option = createMenuOption(label);
        option.setEnabled(enabled);
        option.setFocusable(enabled);
        if (!enabled) option.setTextColor(DISABLED_COLOR);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        if (column.getChildCount() > 0) params.topMargin = dp(1);
        column.addView(option, params);
    }

    private void showMainMenu() {
        FrameLayout root = createMenuRoot(false);
        addMenuOption(currentMenuColumn, "Budokai Tenkaichi 3", true);
        addMenuOption(currentMenuColumn, "Budokai 3 HD (Beta)", false);
        currentMenuRoot = root;
        menuScreen = 0;
        setContentView(root);
        applyImmersiveMode();
    }

    private void showBudokaiTenkaichi3Menu() {
        FrameLayout root = createMenuRoot(true);
        addMenuOption(currentMenuColumn, "Empezar", true);
        addMenuOption(currentMenuColumn, "Mods", true);
        addMenuOption(currentMenuColumn, "Opciones", true);
        addMenuOption(currentMenuColumn, "Avanzado", true);
        addMenuOption(currentMenuColumn, "Registro de actualización", true);
        currentMenuRoot = root;
        menuScreen = 1;
        setContentView(root);
        applyImmersiveMode();
    }

    private void showEmpezarMenu() {
        FrameLayout root = createMenuRoot(true);
        addMenuOption(currentMenuColumn, "Jugar", true);
        addMenuOption(currentMenuColumn, "Biblioteca", true);
        currentMenuRoot = root;
        menuScreen = 2;
        activePanel = 0;
        activeSidePanel = null;
        setContentView(root);
        applyImmersiveMode();
    }

    private GradientDrawable panelBackground(int color, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), Color.argb(105, 255, 255, 255));
        return drawable;
    }

    private TextView createPanelText(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size);
        text.setTypeface(launcherTypeface);
        text.setLetterSpacing(0.025f);
        text.setGravity(Gravity.CENTER_VERTICAL);
        return text;
    }

    private void addPanelAction(LinearLayout content, String label, boolean enabled) {
        TextView action = createPanelText(label, 15, enabled ? NORMAL_COLOR : DISABLED_COLOR);
        action.setPadding(dp(16), dp(8), dp(16), dp(8));
        action.setMinHeight(dp(48));
        action.setBackground(panelBackground(
                enabled ? Color.argb(48, 255, 255, 255) : Color.argb(22, 255, 255, 255), 8));
        action.setEnabled(enabled);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(10);
        content.addView(action, params);
        if (enabled) {
            action.setOnClickListener(v -> android.widget.Toast.makeText(this,
                    "Esta función se conectará en la siguiente etapa.",
                    android.widget.Toast.LENGTH_SHORT).show());
        }
    }

    private void showSidePanel(int panel) {
        if (transitioning || menuScreen != 2 || panel < 1 || panel > 2) return;
        if (activePanel == panel && activeSidePanel != null) return;
        if (activeSidePanel != null) {
            activeSidePanel.animate().cancel();
            currentMenuRoot.removeView(activeSidePanel);
        }

        activePanel = panel;
        FrameLayout panelRoot = new FrameLayout(this);
        panelRoot.setBackground(panelBackground(Color.argb(226, 8, 10, 17), 16));
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.62f),
                FrameLayout.LayoutParams.MATCH_PARENT, Gravity.END);
        panelParams.setMargins(0, dp(22), dp(22), dp(22));
        panelRoot.setLayoutParams(panelParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.TOP);
        content.setPadding(dp(26), dp(26), dp(26), dp(22));
        panelRoot.addView(content, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        TextView title = createPanelText(panel == 1 ? "JUGAR" : "BIBLIOTECA", 23, HIGHLIGHT_COLOR);
        content.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(42)));

        TextView subtitle = createPanelText(
                panel == 1
                        ? "Inicia Budokai Tenkaichi 3 con la ISO seleccionada."
                        : "Administra las imágenes ISO de tu biblioteca.",
                12, Color.rgb(210, 210, 210));
        subtitle.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        subtitle.setLetterSpacing(0.01f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(5);
        content.addView(subtitle, subtitleParams);

        if (panel == 1) {
            addPanelAction(content, "JUGAR", true);
            TextView note = createPanelText(
                    "La partida utilizará la instalación que esté seleccionada en Biblioteca.",
                    11, Color.LTGRAY);
            note.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            noteParams.topMargin = dp(14);
            content.addView(note, noteParams);
        } else {
            addPanelAction(content, "IMPORTAR ISO", true);
            TextView section = createPanelText("ISO IMPORTADAS", 14, HIGHLIGHT_COLOR);
            LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
            sectionParams.topMargin = dp(18);
            content.addView(section, sectionParams);

            TextView empty = createPanelText("Todavía no hay ISO en la biblioteca.", 12, Color.LTGRAY);
            empty.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(18), dp(12), dp(18));
            empty.setBackground(panelBackground(Color.argb(35, 255, 255, 255), 8));
            content.addView(empty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(76)));

            TextView hint = createPanelText(
                    "Las ISO compatibles (USA: SLUS-21678) aparecerán aquí para que puedas elegir cuál utilizar.",
                    11, Color.LTGRAY);
            hint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            hintParams.topMargin = dp(12);
            content.addView(hint, hintParams);
        }

        currentMenuRoot.addView(panelRoot);
        activeSidePanel = panelRoot;
        panelRoot.setTranslationX(dp(90));
        panelRoot.setAlpha(0f);
        panelRoot.animate().translationX(0f).alpha(1f)
                .setDuration(TRANSITION_IN_DURATION).start();
    }

    private void hideSidePanel(Runnable after) {
        if (activeSidePanel == null) {
            if (after != null) after.run();
            return;
        }
        FrameLayout panel = activeSidePanel;
        activeSidePanel = null;
        activePanel = 0;
        panel.animate().translationX(dp(90)).alpha(0f)
                .setDuration(TRANSITION_OUT_DURATION)
                .withEndAction(() -> {
                    if (currentMenuRoot != null) currentMenuRoot.removeView(panel);
                    if (after != null) after.run();
                }).start();
    }

    private TextView findOptionAt(LinearLayout column, float x, float y) {
        for (int i = 0; i < column.getChildCount(); i++) {
            View child = column.getChildAt(i);
            if (!(child instanceof TextView) || !child.isEnabled()) continue;
            Rect bounds = new Rect();
            child.getHitRect(bounds);
            if (bounds.contains((int) x, (int) y)) return (TextView) child;
        }
        return null;
    }

    private void updateHighlight(LinearLayout column, float x, float y) {
        TextView target = findOptionAt(column, x, y);
        if (highlightedOption == target) return;
        clearHighlight();
        highlightedOption = target;
        if (highlightedOption != null) {
            highlightedOption.setTextColor(HIGHLIGHT_COLOR);
            highlightedOption.setShadowLayer(dp(10.25f), 0, 0, Color.rgb(255, 183, 35));
            highlightedOption.animate().scaleX(1.025f).scaleY(1.025f)
                    .setDuration(110).start();
        }
    }

    private void clearHighlight() {
        if (highlightedOption != null) {
            highlightedOption.setTextColor(menuScreen == 0
                    && !highlightedOption.isEnabled() ? DISABLED_COLOR : NORMAL_COLOR);
            highlightedOption.setShadowLayer(0, 0, 0, Color.TRANSPARENT);
            highlightedOption.animate().scaleX(1.0f).scaleY(1.0f)
                    .setDuration(110).start();
            highlightedOption = null;
        }
    }

    private void attachMenuInput(LinearLayout column) {
        column.setOnTouchListener((view, event) -> {
            if (transitioning) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_POINTER_DOWN:
                    updateHighlight(column, event.getX(), event.getY());
                    return true;
                case MotionEvent.ACTION_UP:
                    TextView selected = findOptionAt(column, event.getX(), event.getY());
                    clearHighlight();
                    if (selected != null) onOptionSelected(selected);
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    clearHighlight();
                    return true;
                default:
                    return true;
            }
        });
        column.setOnHoverListener((view, event) -> {
            if (transitioning) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_HOVER_ENTER:
                case MotionEvent.ACTION_HOVER_MOVE:
                    updateHighlight(column, event.getX(), event.getY());
                    return true;
                case MotionEvent.ACTION_HOVER_EXIT:
                    clearHighlight();
                    return true;
                default:
                    return false;
            }
        });
    }

    private void onOptionSelected(TextView option) {
        if (menuScreen == 0
                && "Budokai Tenkaichi 3".contentEquals(option.getText())) {
            transitionToBudokaiTenkaichi3Menu();
        } else if (menuScreen == 1
                && "Empezar".contentEquals(option.getText())) {
            transitionToEmpezarMenu();
        } else if (menuScreen == 2
                && "Jugar".contentEquals(option.getText())) {
            showSidePanel(1);
        } else if (menuScreen == 2
                && "Biblioteca".contentEquals(option.getText())) {
            showSidePanel(2);
        }
    }

    private void transitionToEmpezarMenu() {
        if (transitioning || currentMenuRoot == null) return;
        transitioning = true;
        clearHighlight();

        FrameLayout outgoingRoot = currentMenuRoot;
        outgoingRoot.animate()
                .translationX(-dp(70))
                .alpha(0f)
                .setDuration(TRANSITION_OUT_DURATION)
                .withEndAction(() -> {
                    showEmpezarMenu();
                    FrameLayout incomingRoot = currentMenuRoot;
                    incomingRoot.setTranslationX(dp(70));
                    incomingRoot.setAlpha(0f);
                    incomingRoot.animate()
                            .translationX(0f)
                            .alpha(1f)
                            .setDuration(TRANSITION_IN_DURATION)
                            .withEndAction(() -> transitioning = false)
                            .start();
                })
                .start();
    }

    private void transitionToBudokaiTenkaichi3Menu() {
        if (transitioning || currentMenuRoot == null) return;
        transitioning = true;
        clearHighlight();

        FrameLayout outgoingRoot = currentMenuRoot;
        outgoingRoot.animate()
                .translationX(-dp(70))
                .alpha(0f)
                .setDuration(TRANSITION_OUT_DURATION)
                .withEndAction(() -> {
                    showBudokaiTenkaichi3Menu();
                    FrameLayout incomingRoot = currentMenuRoot;
                    incomingRoot.setTranslationX(dp(70));
                    incomingRoot.setAlpha(0f);
                    incomingRoot.animate()
                            .translationX(0f)
                            .alpha(1f)
                            .setDuration(TRANSITION_IN_DURATION)
                            .withEndAction(() -> transitioning = false)
                            .start();
                })
                .start();
    }

    private void navigateBack() {
        if (transitioning || menuScreen == 0 || currentMenuRoot == null) return;
        if (activeSidePanel != null) {
            hideSidePanel(null);
            return;
        }
        transitioning = true;
        clearHighlight();

        FrameLayout outgoingRoot = currentMenuRoot;
        outgoingRoot.animate()
                .translationX(dp(70))
                .alpha(0f)
                .setDuration(TRANSITION_OUT_DURATION)
                .withEndAction(() -> {
                    if (menuScreen == 2) {
                        showBudokaiTenkaichi3Menu();
                    } else {
                        showMainMenu();
                    }
                    FrameLayout incomingRoot = currentMenuRoot;
                    incomingRoot.setTranslationX(-dp(70));
                    incomingRoot.setAlpha(0f);
                    incomingRoot.animate()
                            .translationX(0f)
                            .alpha(1f)
                            .setDuration(TRANSITION_IN_DURATION)
                            .withEndAction(() -> transitioning = false)
                            .start();
                })
                .start();
    }

    @Override
    public void onBackPressed() {
        if (!transitioning && menuScreen > 0) {
            navigateBack();
        }
        // On the first launcher screen, keep the app open instead of exiting.
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        launcherTypeface = Typeface.createFromAsset(
                getAssets(), "fonts/Barge-Black.otf");
        applyImmersiveMode();
        showMainMenu();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
        else clearHighlight();
    }
}
