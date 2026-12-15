package com.example.choreoforge.movement;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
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

import java.util.ArrayList;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class MovementDetailActivityTest {

    private ChoreoForgeDatabase database;

    private int testTemplateId;
    private int responseTemplateId;

    private final List<Integer> additionalTemplateIds = new ArrayList<>();

    private static final String TEST_NAME = "CFTEST_DetailMovement";
    private static final String TEST_DESCRIPTION = "Test movement description for detail screen.";
    private static final String RESPONSE_NAME = "CFTEST_ResponseMovement";

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        database = DatabaseProvider.getDatabase(context);

        MovementTemplate template = new MovementTemplate(TEST_NAME, TEST_DESCRIPTION,
                "Attack", true, true,
                "Test usage notes for this movement.", true);

        testTemplateId = (int) database.movementTemplateDao().insert(template);

        MovementTemplate response = new MovementTemplate(RESPONSE_NAME,
                "Test response description.", "Defense", false,
                false, "Test response notes.", false);

        responseTemplateId = (int) database.movementTemplateDao().insert(response);

        database.movementConnectionDao().insert(
                new MovementConnection(testTemplateId, responseTemplateId, "Response"));
    }

    @After
    public void tearDown() {
        if (database == null) {
            return;
        }

        if (testTemplateId != 0) {
            List<MovementConnection> connections =
                    database.movementConnectionDao().getConnectionsForTemplate(testTemplateId);

            for (MovementConnection connection : connections) {
                database.movementConnectionDao().delete(connection);
            }
        }

        deleteTemplate(testTemplateId);
        deleteTemplate(responseTemplateId);

        for (Integer id : additionalTemplateIds) {
            deleteTemplate(id);
        }
    }

    @Test
    public void movementDetailsDisplayCorrectly() {
        try (ActivityScenario<MovementDetailActivity> scenario = launchDetailActivity(testTemplateId)) {
            waitForText(TEST_NAME);

            onView(withId(R.id.detailName)).check(matches(withText(TEST_NAME)));
            onView(withId(R.id.detailCategory)).check(matches(withText("Attack")));
            onView(withId(R.id.detailDescription)).check(matches(withText(TEST_DESCRIPTION)));
            onView(withId(R.id.detailUsageNotes)).check(matches(withText("Test usage notes for this movement.")));
        }
    }

    @Test
    public void movementDisplaysCorrectEdgeAndOffHandSettings() {
        try (ActivityScenario<MovementDetailActivity> scenario = launchDetailActivity(testTemplateId)) {
            waitForText(TEST_NAME);

            onView(withId(R.id.detailEdgeCheck)).check(matches(withText("Edge check: Required")));
            onView(withId(R.id.detailOffHand)).check(matches(withText("Off-hand use: Supported")));
        }
    }

    @Test
    public void suggestedResponsesAreDisplayed() {
        try (ActivityScenario<MovementDetailActivity> scenario = launchDetailActivity(testTemplateId)) {
            waitForText(TEST_NAME);
            waitForText(RESPONSE_NAME);

            onView(withText(RESPONSE_NAME)).check(matches(isDisplayed()));
            onView(withId(R.id.noResponses)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        }
    }

    @Test
    public void movementWithoutResponsesDisplaysEmptyMessage() {
        int emptyMovementId = createAdditionalMovement("CFTEST_NoResponses",
                "Movement without suggested responses.", "General",
                false, false, "", true);

        try (ActivityScenario<MovementDetailActivity> scenario = launchDetailActivity(emptyMovementId)) {

            waitForText("CFTEST_NoResponses");

            onView(withId(R.id.noResponses)).check(matches(isDisplayed()));

            onView(withId(R.id.noResponses)).check(matches(withText(R.string.no_suggested_responses_available)));
        }
    }

    @Test
    public void emptyOptionalInformationDisplaysFallbackText() {
        int emptyMovementId = createAdditionalMovement("CFTEST_EmptyFields", "",
                "General", false, false,
                "", true);

        try (ActivityScenario<MovementDetailActivity> scenario = launchDetailActivity(emptyMovementId)) {
            waitForText("CFTEST_EmptyFields");

            onView(withId(R.id.detailDescription)).check(matches(withText("No description available.")));
            onView(withId(R.id.detailUsageNotes)).check(matches(withText("No additional usage notes.")));
        }
    }

    @Test
    public void customMovementDisplaysEditAndManageButtons() {
        try (ActivityScenario<MovementDetailActivity> scenario = launchDetailActivity(testTemplateId)) {

            waitForText(TEST_NAME);

            onView(withId(R.id.btnEditScene)).check(matches(isDisplayed()));
            onView(withId(R.id.btnManageResponses)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void standardMovementHidesEditAndManageButtons() {
        try (ActivityScenario<MovementDetailActivity> scenario =launchDetailActivity(responseTemplateId)) {

            waitForText(RESPONSE_NAME);

            onView(withId(R.id.btnEditScene)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
            onView(withId(R.id.btnManageResponses)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
        }
    }

    private ActivityScenario<MovementDetailActivity> launchDetailActivity(int templateId) {

        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MovementDetailActivity.class);

        intent.putExtra("templateId", templateId);

        return ActivityScenario.launch(intent);
    }

    private int createAdditionalMovement(String name, String description, String category,
                                         boolean requiresEdgeCheck, boolean supportsOffHand,
                                         String usageNotes, boolean isCustom) {

        MovementTemplate template = new MovementTemplate(name, description, category,
                requiresEdgeCheck, supportsOffHand, usageNotes, isCustom);

        int id = (int) database.movementTemplateDao().insert(template);

        additionalTemplateIds.add(id);

        return id;
    }

    private void deleteTemplate(int templateId) {
        if (templateId == 0) {
            return;
        }

        MovementTemplate template = database.movementTemplateDao().getTemplateById(templateId);

        if (template != null) {
            database.movementTemplateDao().delete(template);
        }
    }

    private void waitForText(String expectedText) {
        long startTime = SystemClock.elapsedRealtime();

        while (SystemClock.elapsedRealtime() - startTime < 5000) {

            try {
                onView(withText(expectedText)).check(matches(isDisplayed()));

                return;
            } catch (RuntimeException | AssertionError ignored) {
                SystemClock.sleep(50);
            }
        }

        fail("Expected text was not displayed: " + expectedText);
    }
}