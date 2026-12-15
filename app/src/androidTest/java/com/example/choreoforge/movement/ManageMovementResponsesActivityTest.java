package com.example.choreoforge.movement;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementConnection;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(AndroidJUnit4.class)
public class ManageMovementResponsesActivityTest {

    private ChoreoForgeDatabase database;

    private int sourceTemplateId;
    private int responseOneId;
    private int responseTwoId;

    private static final String SOURCE_NAME = "CFTEST_ResponseSource";
    private static final String RESPONSE_ONE_NAME = "CFTEST_ParryOne";
    private static final String RESPONSE_TWO_NAME = "CFTEST_ParryTwo";
    private static final String RESPONSE_ONE_LABEL = RESPONSE_ONE_NAME + "  ·  Defense";
    private static final String RESPONSE_TWO_LABEL = RESPONSE_TWO_NAME + "  ·  Defense";

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        database = DatabaseProvider.getDatabase(context);

        sourceTemplateId = insertTemplate(SOURCE_NAME, "Test source movement.", "Attack");
        responseOneId = insertTemplate(RESPONSE_ONE_NAME, "First test response.", "Defense");
        responseTwoId = insertTemplate(RESPONSE_TWO_NAME, "Second test response.", "Defense");

        assertTrue("Source movement was not inserted.", sourceTemplateId > 0);
        assertTrue("First response was not inserted.", responseOneId > 0);
        assertTrue("Second response was not inserted.", responseTwoId > 0);

        assertNotNull(
                "Source movement could not be retrieved from the database.",
                database.movementTemplateDao().getTemplateById(sourceTemplateId));

        assertNotNull(
                "First response could not be retrieved from the database.",
                database.movementTemplateDao().getTemplateById(responseOneId));

        assertNotNull(
                "Second response could not be retrieved from the database.",
                database.movementTemplateDao().getTemplateById(responseTwoId));

        database.movementConnectionDao().insert(
                new MovementConnection(sourceTemplateId, responseOneId, "Response")
        );
    }

    @After
    public void tearDown() {
        if (database == null) {
            return;
        }

        if (sourceTemplateId != 0) {
            List<MovementConnection> connections =
                    database.movementConnectionDao().getConnectionsForTemplate(sourceTemplateId);

            for (MovementConnection connection : connections) {
                database.movementConnectionDao().delete(connection);
            }
        }

        deleteTemplate(sourceTemplateId);
        deleteTemplate(responseOneId);
        deleteTemplate(responseTwoId);
    }

    @Test
    public void responseManagementScreenDisplaysCorrectInformation() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {

            waitForViewText();

            onView(withId(R.id.responseScreenTitle)).check(matches(withText("Responses for " + SOURCE_NAME)));
            waitForScrollableViewText(RESPONSE_ONE_LABEL);

            onView(withText(RESPONSE_ONE_LABEL)).check(matches(isDisplayed()));
            waitForScrollableViewText(RESPONSE_TWO_LABEL);

            onView(withText(RESPONSE_TWO_LABEL)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void sourceMovementDoesNotAppearAsAvailableResponse() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {

            waitForViewText();

            onView(withText(SOURCE_NAME)).check(doesNotExist());
        }
    }

    @Test
    public void previouslySavedResponsesAreInitiallyChecked() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {

            waitForViewText();

            waitForScrollableViewText(RESPONSE_ONE_LABEL);
            onView(withText(RESPONSE_ONE_LABEL)).check(matches(isChecked()));

            waitForScrollableViewText(RESPONSE_TWO_LABEL);

            onView(withText(RESPONSE_TWO_LABEL)).check(matches(ViewMatchers.isNotChecked()));
        }
    }

    @Test
    public void selectingAdditionalResponseSavesConnection() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {
            waitForViewText();

            waitForScrollableViewText(RESPONSE_TWO_LABEL);

            onView(withText(RESPONSE_TWO_LABEL)).perform(click());
            onView(withId(R.id.btnSaveResponses)).perform(click());

            waitForConnections(sourceTemplateId, responseOneId, responseTwoId);
        }
    }

    @Test
    public void deselectingResponseRemovesConnection() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {
            waitForViewText();

            waitForScrollableViewText(RESPONSE_ONE_LABEL);

            onView(withText(RESPONSE_ONE_LABEL)).check(matches(isChecked()));
            onView(withText(RESPONSE_ONE_LABEL)).perform(click());
            onView(withId(R.id.btnSaveResponses)).perform(click());

            waitForConnections(sourceTemplateId);
        }
    }

    @Test
    public void cancelingChangesPreservesExistingResponses() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {
            waitForViewText();

            waitForScrollableViewText(RESPONSE_TWO_LABEL);

            onView(withText(RESPONSE_TWO_LABEL)).perform(click());
            onView(withId(R.id.btnCancelResponses)).perform(click());

            waitForConnections(sourceTemplateId, responseOneId);
        }
    }

    @Test
    public void savingWithoutSelectedResponsesRemovesAllConnections() {
        try (ActivityScenario<ManageMovementResponsesActivity> scenario = launchActivity()) {

            waitForViewText();

            waitForScrollableViewText(RESPONSE_ONE_LABEL);

            onView(withText(RESPONSE_ONE_LABEL)).perform(click());
            onView(withId(R.id.btnSaveResponses)).perform(click());

            waitForConnections(sourceTemplateId);
        }
    }

    private ActivityScenario<ManageMovementResponsesActivity> launchActivity() {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                ManageMovementResponsesActivity.class);

        intent.putExtra("templateId", sourceTemplateId);

        return ActivityScenario.launch(intent);
    }

    private int insertTemplate(String name, String description, String category) {
        MovementTemplate template = new MovementTemplate(name, description, category,
                false, false,
                "Instrumentation test movement.", true);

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

    private void waitForViewText() {
        long startTime = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - startTime < 10000) {

            try {
                onView(withText("Responses for CFTEST_ResponseSource")).check(matches(isDisplayed()));

                return;
            } catch (RuntimeException | AssertionError ignored) {
                SystemClock.sleep(100);
            }
        }

        fail("Expected view was not displayed: " + "Responses for CFTEST_ResponseSource");
    }

    private void waitForScrollableViewText(String expectedText) {
        long startTime = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - startTime < 10000) {
            try {
                onView(withText(expectedText)).perform(scrollTo()).check(matches(isDisplayed()));

                return;
            } catch (RuntimeException | AssertionError ignored) {
                SystemClock.sleep(100);
            }
        }

        fail("Expected response checkbox was not displayed: " + expectedText);
    }

    private void waitForConnections(int sourceId, Integer... expectedResponseIds) {
        Set<Integer> expected = new HashSet<>(Arrays.asList(expectedResponseIds));
        long startTime = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - startTime < 10000) {
            Set<Integer> actual = getResponseIds(sourceId);

            if (expected.equals(actual)) {
                return;
            }

            SystemClock.sleep(100);
        }

        assertEquals("Saved response connections did not match expectations.", expected, getResponseIds(sourceId));
    }

    private Set<Integer> getResponseIds(int sourceId) {
        List<MovementConnection> connections = database.movementConnectionDao().getConnectionsByType(sourceId, "Response");
        Set<Integer> responseIds = new HashSet<>();

        for (MovementConnection connection : connections) {
            responseIds.add(connection.getResponseTemplateId());
        }

        return responseIds;
    }
}