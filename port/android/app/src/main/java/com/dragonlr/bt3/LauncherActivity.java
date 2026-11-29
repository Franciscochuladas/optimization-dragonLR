package com.dragonlr.bt3;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class LauncherActivity extends Activity {
    private static final int NORMAL_COLOR = Color.WHITE;
    private static final int HIGHLIGHT_COLOR = Color.rgb(255, 207, 80);
    private static final int DISABLED_COLOR = Color.rgb(195, 195, 195);
    private static final long TRANSITION_OUT_DURATION = 220;
    private static final long TRANSITION_IN_DURATION = 260;

    private TextView highlightedOption;
    private LinearLayout currentMenuRoot;
    private Typeface launcherTypeface;
    private boolean transitioning;
    private int menuScreen = 0;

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

    private LinearLayout createMenuRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setClickable(true);
        root.setPadding(dp(38), 0, dp(20), 0);
        attachMenuInput(root);
        return root;
    }

    private void addMenuOption(LinearLayout root, String label, boolean enabled) {
        TextView option = createMenuOption(label);
        option.setEnabled(enabled);
        option.setFocusable(enabled);
        if (!enabled) option.setTextColor(DISABLED_COLOR);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        if (root.getChildCount() > 0) params.topMargin = dp(1);
        root.addView(option, params);
    }

    private void showMainMenu() {
        LinearLayout root = createMenuRoot();
        addMenuOption(root, "Budokai Tenkaichi 3", true);
        addMenuOption(root, "Budokai 3 HD (Beta)", false);
        currentMenuRoot = root;
        setContentView(root);
        applyImmersiveMode();
    }

    private void showBudokaiTenkaichi3Menu() {
        LinearLayout root = createMenuRoot();
        addMenuOption(root, "Jugar", true);
        addMenuOption(root, "Mods", true);
        addMenuOption(root, "Opciones", true);
        addMenuOption(root, "Avanzado", true);
        addMenuOption(root, "Registro de actualización", true);
        currentMenuRoot = root;
        menuScreen = 1;
        setContentView(root);
        applyImmersiveMode();
    }

    private TextView findOptionAt(LinearLayout root, float x, float y) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (!(child instanceof TextView) || !child.isEnabled()) continue;
            Rect bounds = new Rect();
            child.getHitRect(bounds);
            if (bounds.contains((int) x, (int) y)) return (TextView) child;
        }
        return null;
    }

    private void updateHighlight(LinearLayout root, float x, float y) {
        TextView target = findOptionAt(root, x, y);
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

    private void attachMenuInput(LinearLayout root) {
        root.setOnTouchListener((view, event) -> {
            if (transitioning) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_POINTER_DOWN:
                    updateHighlight(root, event.getX(), event.getY());
                    return true;
                case MotionEvent.ACTION_UP:
                    TextView selected = findOptionAt(root, event.getX(), event.getY());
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
        root.setOnHoverListener((view, event) -> {
            if (transitioning) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_HOVER_ENTER:
                case MotionEvent.ACTION_HOVER_MOVE:
                    updateHighlight(root, event.getX(), event.getY());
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
        }
        // The five game-menu destinations will be connected as their screens are defined.
    }

    private void transitionToBudokaiTenkaichi3Menu() {
        if (transitioning || currentMenuRoot == null) return;
        transitioning = true;
        clearHighlight();

        LinearLayout outgoingRoot = currentMenuRoot;
        outgoingRoot.animate()
                .translationX(-dp(70))
                .alpha(0f)
                .setDuration(TRANSITION_OUT_DURATION)
                .withEndAction(() -> {
                    showBudokaiTenkaichi3Menu();
                    LinearLayout incomingRoot = currentMenuRoot;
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
