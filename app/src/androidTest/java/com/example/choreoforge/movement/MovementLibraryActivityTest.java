package com.example.choreoforge.movement;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.R;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MovementLibraryActivityTest {

    @Test
    public void movementLibraryDisplaysMainComponents() {
        try (ActivityScenario<MovementLibraryActivity> scenario =ActivityScenario.launch(MovementLibraryActivity.class)) {
            onView(withId(R.id.searchInput)).check(matches(isDisplayed()));
            onView(withId(R.id.categorySpinner)).check(matches(isDisplayed()));
            onView(withId(R.id.movementRecyclerView)).check(matches(isDisplayed()));
            onView(withId(R.id.resultCount)).check(matches(isDisplayed()));
            onView(withId(R.id.btnAddCustomMovement)).check(matches(isDisplayed()));
            onView(withId(R.id.btnBack)).check(matches(isDisplayed()));
        }
    }
}