package com.example.choreoforge.ui;

import android.view.View;
import android.view.Window;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class WindowInsetsHelper {

    private WindowInsetsHelper() {
        // Utility class
    }

    public static void apply(View root, Window window) {

        WindowCompat.setDecorFitsSystemWindows(window, false);

        WindowCompat.getInsetsController(window, root)
                .setAppearanceLightStatusBars(true);

        WindowCompat.getInsetsController(window, root)
                .setAppearanceLightNavigationBars(true);

        final int initialLeft = root.getPaddingLeft();
        final int initialTop = root.getPaddingTop();
        final int initialRight = root.getPaddingRight();
        final int initialBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {

            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            Insets ime = windowInsets.getInsets(
                    WindowInsetsCompat.Type.ime()
            );

            int bottomInset = Math.max(systemBars.bottom, ime.bottom);

            view.setPadding(
                    initialLeft + systemBars.left,
                    initialTop + systemBars.top,
                    initialRight + systemBars.right,
                    initialBottom + bottomInset
            );

            return windowInsets;
        });

        ViewCompat.requestApplyInsets(root);
    }
}