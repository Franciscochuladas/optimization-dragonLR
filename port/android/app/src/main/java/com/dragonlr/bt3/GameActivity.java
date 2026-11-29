package com.dragonlr.bt3;

import android.os.Bundle;
import android.view.ViewGroup;

import org.libsdl.app.SDLActivity;

/** SDL's activity with the on-screen controller on top (port/android/loader.cpp). */
public class GameActivity extends SDLActivity {
    static native boolean nativeRunning();
    static native void nativeButton(int button, boolean down);
    static native void nativeAxis(int axis, int value);

    @Override
    protected String[] getLibraries() {
        // libbt3.so is not named here: libmain.so loads it at the address it needs.
        return new String[] {"SDL3", "main"};
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        DiagnosticsManager.installCrashHandler(this);
        DiagnosticsManager.startSession(this);
        DiagnosticsManager.record("Actividad del juego iniciada.");
        if (mLayout != null) { // (null when SDL's libraries could not be loaded: SDL shows why)
            mLayout.addView(new TouchControls(this), new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    @Override
    protected void onDestroy() {
        DiagnosticsManager.finishSession("La actividad del juego se cerró normalmente.");
        super.onDestroy();
    }
}
