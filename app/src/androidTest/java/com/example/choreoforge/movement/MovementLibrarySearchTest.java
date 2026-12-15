package com.example.choreoforge.movement;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.os.SystemClock;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MovementLibrarySearchTest {

    private ChoreoForgeDatabase database;
    private int testTemplateId;

    private static final String TEST_NAME = "CFTEST_UNIQUE_Cut";

    private static final String TEST_DESCRIPTION = "CFTEST_DESCRIPTION_DescendingMovement";

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        database = DatabaseProvider.getDatabase(context);

        MovementTemplate template = new MovementTemplate(TEST_NAME, TEST_DESCRIPTION,
                "Attack", false, false, "Created for instrumentation testing.", true);

        testTemplateId = (int) database.movementTemplateDao().insert(template);
    }

    @After
    public void tearDown() {
        if (database != null && testTemplateId != 0) {
            MovementTemplate template = database.movementTemplateDao().getTemplateById(testTemplateId);

            if (template != null) {
                database.movementTemplateDao().delete(template);
            }
        }
    }

    @Test
    public void searchFindsMovementByName() {
        try (ActivityScenario<MovementLibraryActivity> scenario = ActivityScenario.launch(MovementLibraryActivity.class)) {

            onView(withId(R.id.searchInput)).perform(replaceText("CFTEST_UNIQUE"));

            waitForResultCount(scenario, "1 movements");

            onView(withId(R.id.resultCount)).check(matches(withText("1 movements")));
        }
    }

    @Test
    public void searchFindsMovementByDescription() {
        try (ActivityScenario<MovementLibraryActivity> scenario = ActivityScenario.launch(MovementLibraryActivity.class)) {

            onView(withId(R.id.searchInput)).perform(replaceText("Thrust one of the four main body marks or center mass."));

            waitForResultCount(scenario, "1 movements");

            onView(withId(R.id.resultCount)).check(matches(withText("1 movements")));
        }
    }

    @Test
    public void searchDisplaysZeroResultsWhenNoMovementMatches() {
        try (ActivityScenario<MovementLibraryActivity> scenario = ActivityScenario.launch(MovementLibraryActivity.class)) {
            onView(withId(R.id.searchInput)).perform(replaceText("CFTEST_UNIQUE"));

            waitForResultCount(scenario, "1 movements");

            onView(withId(R.id.searchInput)).perform(replaceText("CFTEST_DOES_NOT_EXIST"));

            waitForResultCount(scenario, "0 movements");

            onView(withId(R.id.resultCount)).check(matches(withText("0 movements")));
        }
    }

    @Test
    public void categoryFilterShowsMatchingMovements() {
        try (ActivityScenario<MovementLibraryActivity> scenario = ActivityScenario.launch(MovementLibraryActivity.class)) {

            onView(withId(R.id.searchInput)).perform(replaceText("CFTEST_UNIQUE"));

            waitForResultCount(scenario, "1 movements");

            selectCategory("Attack");

            waitForResultCount(scenario, "1 movements");

            onView(withId(R.id.resultCount)).check(matches(withText("1 movements")));

            selectCategory("Defense");

            waitForResultCount(scenario, "0 movements");

            onView(withId(R.id.resultCount)).check(matches(withText("0 movements")));
        }
    }

    @Test
    public void allCategoriesShowsMatchingMovements() {
        try (ActivityScenario<MovementLibraryActivity> scenario = ActivityScenario.launch(MovementLibraryActivity.class)) {
            onView(withId(R.id.searchInput)).perform(replaceText("CFTEST_UNIQUE"));

            waitForResultCount(scenario, "1 movements");
            selectCategory("Defense");

            waitForResultCount(scenario, "0 movements");
            selectCategory("All Categories");

            waitForResultCount(scenario, "1 movements");

            onView(withId(R.id.resultCount)).check(matches(withText("1 movements")));
        }
    }

    private void selectCategory(String category) {
        onView(withId(R.id.categorySpinner))
                .perform(click());

        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
    }

    private void waitForResultCount(ActivityScenario<MovementLibraryActivity> scenario, String expected, long timeoutMillis) {
        long startTime = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - startTime < timeoutMillis) {
            String[] actual = {null};

            scenario.onActivity(activity -> {
                TextView count = activity.findViewById(R.id.resultCount);

                if (count != null) {
                    actual[0] = count.getText().toString();
                }
            });

            if (expected.equals(actual[0])) {
                return;
            }

            SystemClock.sleep(50);
        }

        String[] actual = {null};

        scenario.onActivity(activity -> {
            TextView count = activity.findViewById(R.id.resultCount);

            if (count != null) {
                actual[0] = count.getText().toString();
            }
        });

        assertEquals("Movement result count did not update correctly.", expected, actual[0]);
    }

    private void waitForResultCount(ActivityScenario<MovementLibraryActivity> scenario, String expected) {
        waitForResultCount(scenario, expected, 5000);
    }
}