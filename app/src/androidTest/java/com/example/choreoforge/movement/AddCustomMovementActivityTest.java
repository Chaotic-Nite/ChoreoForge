package com.example.choreoforge.movement;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class AddCustomMovementActivityTest {
    private ChoreoForgeDatabase database;
    private int fixtureTemplateId;

    private static final String NEW_MOVEMENT_NAME = "CFTEST_CustomMovement";
    private static final String NEW_DESCRIPTION = "CFTEST_CustomDescription";
    private static final String NEW_NOTES = "CFTEST_CustomNotes";
    private static final String EDITED_MOVEMENT_NAME = "CFTEST_EditedMovement";
    private static final String EDITED_DESCRIPTION = "CFTEST_EditedDescription";
    private static final String EDITED_NOTES = "CFTEST_EditedNotes";
    private static final String ORIGINAL_MOVEMENT_NAME = "CFTEST_OriginalMovement";

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = DatabaseProvider.getDatabase(context);
        fixtureTemplateId = 0;

        deleteTemplateByName(NEW_MOVEMENT_NAME);
        deleteTemplateByName(EDITED_MOVEMENT_NAME);
        deleteTemplateByName(ORIGINAL_MOVEMENT_NAME);
    }

    @After
    public void tearDown() {
        if (database != null && fixtureTemplateId > 0) deleteTemplate(fixtureTemplateId);
        deleteTemplateByName(NEW_MOVEMENT_NAME);
        deleteTemplateByName(EDITED_MOVEMENT_NAME);
        deleteTemplateByName(ORIGINAL_MOVEMENT_NAME);
    }

    @Test
    public void screenDisplaysRequiredControls() {
        try (ActivityScenario<AddCustomMovementActivity> scenario = launchCreateActivity()) {
            onView(withId(R.id.inputMovementName)).check(matches(isDisplayed()));
            onView(withId(R.id.inputMovementDescription)).check(matches(isDisplayed()));
            onView(withId(R.id.inputMovementNotes)).perform(scrollTo()).check(matches(isDisplayed()));
            onView(withId(R.id.spinnerMovementCategory)).perform(scrollTo()).check(matches(isDisplayed()));
            onView(withId(R.id.checkEdgeCheck)).perform(scrollTo()).check(matches(isDisplayed()));
            onView(withId(R.id.checkOffHand)).perform(scrollTo()).check(matches(isDisplayed()));
            onView(withId(R.id.btnSaveMovement)).perform(scrollTo()).check(matches(isDisplayed()));
            onView(withId(R.id.btnCancelMovement)).perform(scrollTo()).check(matches(isDisplayed()));
        }
    }

    @Test
    public void savingWithoutNameShowsValidationError() {
        try (ActivityScenario<AddCustomMovementActivity> scenario = launchCreateActivity()) {
            enterText(R.id.inputMovementDescription, NEW_DESCRIPTION);
            tapButton(scenario, R.id.btnSaveMovement);

            onView(withId(R.id.inputMovementName)).check(matches(hasErrorText("Movement name is required")));

            assertNull(findTemplateByName(NEW_MOVEMENT_NAME));
        }
    }

    @Test
    public void savingWithoutDescriptionShowsValidationError() {
        try (ActivityScenario<AddCustomMovementActivity> scenario = launchCreateActivity()) {
            enterText(R.id.inputMovementName, NEW_MOVEMENT_NAME);
            tapButton(scenario, R.id.btnSaveMovement);

            onView(withId(R.id.inputMovementDescription)).check(matches(hasErrorText("Description is required")));

            assertNull(findTemplateByName(NEW_MOVEMENT_NAME));
        }
    }

    @Test
    public void savingNewCustomMovementInsertsItIntoDatabase() {
        try (ActivityScenario<AddCustomMovementActivity> scenario = launchCreateActivity()) {
            enterText(R.id.inputMovementName, NEW_MOVEMENT_NAME);
            enterText(R.id.inputMovementDescription, NEW_DESCRIPTION);
            enterText(R.id.inputMovementNotes, NEW_NOTES);

            tapCheckbox(scenario, R.id.checkEdgeCheck);
            tapCheckbox(scenario, R.id.checkOffHand);
            tapButton(scenario, R.id.btnSaveMovement);

            waitForTemplate(NEW_MOVEMENT_NAME);

            MovementTemplate saved = findTemplateByName(NEW_MOVEMENT_NAME);

            assertNotNull(saved);

            assertEquals(NEW_DESCRIPTION, saved.getDescription());
            assertEquals(NEW_NOTES, saved.getUsageNotes());
            assertEquals("Attack", saved.getCategory());

            assertTrue(saved.isRequiresEdgeCheck());
            assertTrue(saved.isSupportsOffHand());
            assertTrue(saved.isCustom());
        }
    }

    @Test
    public void editingExistingCustomMovementUpdatesDatabase() {
        fixtureTemplateId = insertTemplate(
        );

        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                AddCustomMovementActivity.class);

        intent.putExtra("editTemplateId", fixtureTemplateId);

        try (ActivityScenario<AddCustomMovementActivity> scenario = ActivityScenario.launch(intent)) {
            waitForFieldText(R.id.inputMovementName, ORIGINAL_MOVEMENT_NAME);

            enterText(R.id.inputMovementName, EDITED_MOVEMENT_NAME);
            enterText(R.id.inputMovementDescription, EDITED_DESCRIPTION);
            enterText(R.id.inputMovementNotes, EDITED_NOTES);

            tapCheckbox(scenario, R.id.checkEdgeCheck);
            tapCheckbox(scenario, R.id.checkOffHand);

            tapButton(scenario, R.id.btnSaveMovement);

            waitForTemplate(EDITED_MOVEMENT_NAME);

            MovementTemplate updated = database.movementTemplateDao().getTemplateById(fixtureTemplateId);

            assertNotNull(updated);

            assertEquals(EDITED_MOVEMENT_NAME, updated.getName());
            assertEquals(EDITED_DESCRIPTION, updated.getDescription());
            assertEquals(EDITED_NOTES, updated.getUsageNotes());
            assertEquals("Defense", updated.getCategory());

            assertTrue(updated.isRequiresEdgeCheck());
            assertTrue(updated.isSupportsOffHand());
            assertTrue(updated.isCustom());
        }
    }

    @Test
    public void cancelingNewMovementDoesNotInsertIt() {
        try (ActivityScenario<AddCustomMovementActivity> scenario = launchCreateActivity()) {
            enterText(R.id.inputMovementName, NEW_MOVEMENT_NAME);
            enterText(R.id.inputMovementDescription, NEW_DESCRIPTION);

            tapButton(scenario, R.id.btnCancelMovement);

            assertNull(findTemplateByName(NEW_MOVEMENT_NAME));
        }
    }

    private ActivityScenario<AddCustomMovementActivity> launchCreateActivity() {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                AddCustomMovementActivity.class);
        return ActivityScenario.launch(intent);
    }

    private void enterText(int viewId, String value) {
        onView(withId(viewId)).perform(scrollTo(), replaceText(value), closeSoftKeyboard());
    }

    private void tapButton(ActivityScenario<AddCustomMovementActivity> scenario, int viewId) {
        scenario.onActivity(activity -> {
            Button button = activity.findViewById(viewId);
            if (button == null || !button.isEnabled()) {
                throw new AssertionError("Button is missing or disabled: " + viewId);
            }
            button.performClick();
        });
    }

    private void tapCheckbox(ActivityScenario<AddCustomMovementActivity> scenario, int viewId) {
        scenario.onActivity(activity -> {
            CheckBox checkbox = activity.findViewById(viewId);
            if (checkbox == null || !checkbox.isEnabled()) {
                throw new AssertionError("Checkbox is missing or disabled: " + viewId);
            }
            checkbox.performClick();
        });
    }

    private int insertTemplate() {
        MovementTemplate template = new MovementTemplate(AddCustomMovementActivityTest.ORIGINAL_MOVEMENT_NAME,
                "Original description", "Defense", false,
                false, "Original notes", true);

        return (int) database.movementTemplateDao().insert(template);
    }

    private void deleteTemplate(int templateId) {
        if (templateId <= 0) {
            return;
        }

        MovementTemplate template = database.movementTemplateDao().getTemplateById(templateId);

        if (template != null) {
            database.movementTemplateDao().delete(template);
        }
    }

    private void deleteTemplateByName(String name) {
        MovementTemplate template = findTemplateByName(name);

        if (template != null) {
            database.movementTemplateDao().delete(template);
        }
    }

    private MovementTemplate findTemplateByName(String name) {
        List<MovementTemplate> templates = database.movementTemplateDao().getCustomTemplates();

        for (MovementTemplate template : templates) {
            if (name.equals(template.getName())) {
                return template;
            }
        }
        return null;
    }

    private void waitForTemplate(String name) {
        long start = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - start < 10000) {
            if (findTemplateByName(name) != null) {
                return;
            }

            SystemClock.sleep(100);
        }

        assertNotNull("Movement was not saved: " + name, findTemplateByName(name));
    }

    private void waitForFieldText(int viewId, String expectedText) {
        long start = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - start < 10000) {
            try {
                onView(withId(viewId)).check(matches(withText(expectedText)));

                return;
            } catch (RuntimeException | AssertionError ignored) {
                SystemClock.sleep(100);
            }
        }
        onView(withId(viewId)).check(matches(withText(expectedText)));
    }

    private static Matcher<View> hasErrorText(String expected) {
        return new TypeSafeMatcher<View>() {
            @Override
            protected boolean matchesSafely(View view) {
                if (!(view instanceof EditText)) {
                    return false;
                }

                CharSequence error = ((EditText) view).getError();

                return expected.contentEquals(error == null ? "" : error);
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("has error text: ").appendText(expected);
            }
        };
    }
}