package com.dragonlr.bt3;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Rect;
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
    private TextView highlightedOption;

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
        option.setTextSize(19);
        option.setTypeface(android.graphics.Typeface.create(
                "sans-serif-medium", android.graphics.Typeface.NORMAL));
        option.setLetterSpacing(0.035f);
        option.setGravity(Gravity.CENTER_VERTICAL);
        option.setPadding(dp(2), dp(11), dp(18), dp(11));
        option.setBackgroundColor(Color.TRANSPARENT);
        option.setMinHeight(dp(48));
        option.setFocusable(true);
        option.setClickable(false);
        return option;
    }

    private void updateHighlight(LinearLayout root, float x, float y) {
        TextView target = null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (!(child instanceof TextView) || !child.isEnabled()) continue;
            Rect bounds = new Rect();
            child.getHitRect(bounds);
            if (bounds.contains((int) x, (int) y)) {
                target = (TextView) child;
                break;
            }
        }

        if (highlightedOption == target) return;
        clearHighlight();
        highlightedOption = target;
        if (highlightedOption != null) {
            highlightedOption.setTextColor(HIGHLIGHT_COLOR);
            highlightedOption.setShadowLayer(dp(10.25f), 0, 0, Color.rgb(255, 183, 35));
            highlightedOption.animate().scaleX(1.025f).scaleY(1.025f).setDuration(110).start();
        }
    }

    private void clearHighlight() {
        if (highlightedOption != null) {
            highlightedOption.setTextColor(NORMAL_COLOR);
            highlightedOption.setShadowLayer(0, 0, 0, Color.TRANSPARENT);
            highlightedOption.animate().scaleX(1.0f).scaleY(1.0f).setDuration(110).start();
            highlightedOption = null;
        }
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        applyImmersiveMode();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(38), 0, dp(20), 0);

        TextView bt3 = createMenuOption("Budokai Tenkaichi 3");
        TextView bt3hd = createMenuOption("Budokai 3 HD (Beta)");
        bt3hd.setEnabled(false);
        bt3hd.setFocusable(false);
        bt3hd.setTextColor(DISABLED_COLOR);
        root.addView(bt3, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        secondParams.topMargin = dp(5);
        root.addView(bt3hd, secondParams);

        root.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_POINTER_DOWN:
                    updateHighlight(root, event.getX(), event.getY());
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    clearHighlight();
                    return true;
                default:
                    return true;
            }
        });
        root.setOnHoverListener((view, event) -> {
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

        setContentView(root);
        applyImmersiveMode();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
        else clearHighlight();
    }
}
