package com.example.choreoforge.ui;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.MainActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class WindowInsetsHelperTest {

    @Test
    public void apply_addsSystemBarInsetsToOriginalPadding() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {

                View root = new View(activity);

                root.setPadding(10, 20, 30, 40);

                WindowInsetsHelper.apply(root, activity.getWindow());

                WindowInsetsCompat insets =
                        new WindowInsetsCompat.Builder()
                                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(5, 15, 25, 35))
                                .setInsets(WindowInsetsCompat.Type.ime(), Insets.NONE).build();

                ViewCompat.dispatchApplyWindowInsets(root, insets);

                assertEquals(15, root.getPaddingLeft());
                assertEquals(35, root.getPaddingTop());
                assertEquals(55, root.getPaddingRight());
                assertEquals(75, root.getPaddingBottom());
            });
        }
    }

    @Test
    public void apply_usesKeyboardInsetWhenLargerThanSystemBarInset() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {

                View root = new View(activity);

                root.setPadding(10, 20, 30, 40);

                WindowInsetsHelper.apply(root, activity.getWindow());

                WindowInsetsCompat insets =
                        new WindowInsetsCompat.Builder()
                                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(5, 15, 25, 35))
                                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 250)).build();

                ViewCompat.dispatchApplyWindowInsets(root, insets);

                assertEquals(15, root.getPaddingLeft());
                assertEquals(35, root.getPaddingTop());
                assertEquals(55, root.getPaddingRight());
                assertEquals(290, root.getPaddingBottom());
            });
        }
    }

    @Test
    public void apply_usesSystemBarInsetWhenLargerThanKeyboardInset() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {

                View root = new View(activity);

                root.setPadding(10, 20, 30, 40);

                WindowInsetsHelper.apply(root, activity.getWindow());

                WindowInsetsCompat insets =
                        new WindowInsetsCompat.Builder()
                                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(5, 15, 25, 100))
                                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 50)).build();

                ViewCompat.dispatchApplyWindowInsets(root, insets);

                assertEquals(140, root.getPaddingBottom());
            });
        }
    }

    @Test
    public void apply_preservesOriginalPaddingWhenInsetsAreZero() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {

                View root = new View(activity);

                root.setPadding(10, 20, 30, 40);

                WindowInsetsHelper.apply(root, activity.getWindow());

                WindowInsetsCompat insets =
                        new WindowInsetsCompat.Builder()
                                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.NONE)
                                .setInsets(WindowInsetsCompat.Type.ime(), Insets.NONE).build();

                ViewCompat.dispatchApplyWindowInsets(root, insets);

                assertEquals(10, root.getPaddingLeft());
                assertEquals(20, root.getPaddingTop());
                assertEquals(30, root.getPaddingRight());
                assertEquals(40, root.getPaddingBottom());
            });
        }
    }

    @Test
    public void apply_returnsOriginalWindowInsets() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {

                View root = new View(activity);

                WindowInsetsHelper.apply(root, activity.getWindow());

                WindowInsetsCompat insets =
                        new WindowInsetsCompat.Builder()
                                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, 20, 0, 30))
                                .setInsets(WindowInsetsCompat.Type.ime(), Insets.NONE).build();

                WindowInsetsCompat result = ViewCompat.dispatchApplyWindowInsets(root, insets);

                assertSame(insets, result);
            });
        }
    }
}