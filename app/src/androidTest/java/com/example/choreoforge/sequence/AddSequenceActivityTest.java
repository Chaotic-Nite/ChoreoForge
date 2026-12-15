package com.example.choreoforge.sequence;

import android.content.Intent;
import android.os.SystemClock;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.R;
import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Sequence;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class AddSequenceActivityTest extends BaseDaoTest {

    private int sceneId;

    @Before
    public void setUpActivityDatabase() {
        DatabaseProvider.setDatabaseForTesting(database);
        sceneId = createScene("Test Scene");
    }

    @After
    public void tearDownActivityDatabase() {
        DatabaseProvider.clearDatabaseForTesting();
    }

    private ActivityScenario<AddSequenceActivity> launchAddSequence() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), AddSequenceActivity.class);

        intent.putExtra("sceneId", sceneId);

        return ActivityScenario.launch(intent);
    }

    private ActivityScenario<AddSequenceActivity> launchEditSequence(int sequenceId) {

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), AddSequenceActivity.class);

        intent.putExtra("sceneId", sceneId);
        intent.putExtra("sequenceId", sequenceId);

        return ActivityScenario.launch(intent);
    }

    private void waitForSequenceCount(int expectedCount) {
        long timeout = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < timeout) {
            if (database.sequenceDao().getSequencesForScene(sceneId).size() == expectedCount) {
                return;
            }

            SystemClock.sleep(50);
        }

        fail("Timed out waiting for sequence count: " + expectedCount);
    }

    private void waitForSequenceName(int sequenceId, String expectedName) {
        long timeout = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < timeout) {
            Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

            if (sequence != null && expectedName.equals(sequence.getName())) {
                return;
            }

            SystemClock.sleep(50);
        }

        fail("Timed out waiting for sequence update.");
    }

    @Test
    public void createSequence_savesSequence() {
        try (ActivityScenario<AddSequenceActivity> scenario = launchAddSequence()) {

            onView(withId(R.id.inputSequenceName)).perform(replaceText("Opening Exchange"));
            onView(withId(R.id.inputSequenceDescription)).perform(replaceText("The opening fight sequence"));
            onView(withId(R.id.btnSaveSequence)).perform(click());

            waitForSequenceCount(1);

            Sequence sequence = database.sequenceDao().getSequencesForScene(sceneId).get(0);

            assertEquals("Opening Exchange", sequence.getName());
            assertEquals("The opening fight sequence", sequence.getDescription());
        }
    }

    @Test
    public void createSequence_withEmptyName_displaysValidationError() {
        try (ActivityScenario<AddSequenceActivity> scenario = launchAddSequence()) {

            onView(withId(R.id.btnSaveSequence)).perform(click());

            scenario.onActivity(activity -> {
                EditText nameInput = activity.findViewById(R.id.inputSequenceName);

                assertEquals("Sequence name is required", nameInput.getError());
            });

            assertEquals(0, database.sequenceDao().getSequencesForScene(sceneId).size());
        }
    }

    @Test
    public void createSequence_withContinueCountEnabled_savesSetting() {
        try (ActivityScenario<AddSequenceActivity> scenario = launchAddSequence()) {
            onView(withId(R.id.inputSequenceName)).perform(replaceText("Second Exchange"));

            scenario.onActivity(activity -> {
                CheckBox checkbox =activity.findViewById(R.id.checkboxContinueCount);
                checkbox.setChecked(true);
            });

            onView(withId(R.id.btnSaveSequence)).perform(click());

            waitForSequenceCount(1);

            Sequence sequence = database.sequenceDao().getSequencesForScene(sceneId).get(0);

            assertTrue(sequence.isContinueCountFromPrevious());
        }
    }

    @Test
    public void createSequence_withContinueCountDisabled_savesSetting() {
        try (ActivityScenario<AddSequenceActivity> scenario = launchAddSequence()) {
            onView(withId(R.id.inputSequenceName)).perform(replaceText("Opening Exchange"));

            scenario.onActivity(activity -> {
                CheckBox checkbox = activity.findViewById(R.id.checkboxContinueCount);
                checkbox.setChecked(false);
            });

            onView(withId(R.id.btnSaveSequence)).perform(click());

            waitForSequenceCount(1);

            Sequence sequence =database.sequenceDao().getSequencesForScene(sceneId).get(0);

            assertFalse(sequence.isContinueCountFromPrevious());
        }
    }

    @Test
    public void editSequence_updatesExistingSequence() {
        Sequence original = new Sequence(sceneId,"Original Sequence",
                "Original description", 0);

        int sequenceId = (int) database.sequenceDao().insert(original);

        try (ActivityScenario<AddSequenceActivity> scenario = launchEditSequence(sequenceId)) {

            onView(withId(R.id.inputSequenceName)).perform(replaceText("Updated Sequence"));
            onView(withId(R.id.inputSequenceDescription)).perform(replaceText("Updated description"));
            onView(withId(R.id.btnSaveSequence)).perform(click());

            waitForSequenceName(sequenceId, "Updated Sequence");

            Sequence updated = database.sequenceDao().getSequenceById(sequenceId);

            assertNotNull(updated);
            assertEquals("Updated Sequence", updated.getName());
            assertEquals("Updated description", updated.getDescription());
            assertEquals(1, database.sequenceDao().getSequencesForScene(sceneId).size());
        }
    }

    @Test
    public void editSequence_updatesContinueCountSetting() {
        Sequence original = new Sequence(sceneId, "Original Sequence", "Original description", 0);

        original.setContinueCountFromPrevious(false);

        int sequenceId = (int) database.sequenceDao().insert(original);

        try (ActivityScenario<AddSequenceActivity> scenario = launchEditSequence(sequenceId)) {
            onView(withId(R.id.checkboxContinueCount)).perform(click());
            onView(withId(R.id.btnSaveSequence)).perform(click());

            waitForSequenceCount(1);

            Sequence updated = database.sequenceDao().getSequenceById(sequenceId);

            assertTrue(updated.isContinueCountFromPrevious());
        }
    }

    @Test
    public void cancelSequence_doesNotSaveChanges() {
        try (ActivityScenario<AddSequenceActivity> scenario = launchAddSequence()) {

            onView(withId(R.id.inputSequenceName)).perform(replaceText("Cancelled Sequence"));
            onView(withId(R.id.btnCancelSequence)).perform(click());

            assertEquals(0, database.sequenceDao().getSequencesForScene(sceneId).size());
        }
    }

    @Test
    public void editSequence_doesNotModifySequenceFromAnotherScene() {
        int otherSceneId = createScene("Other Scene");
        Sequence otherSequence = new Sequence(otherSceneId, "Other Scene Sequence",
                "Should remain unchanged", 0);

        int otherSequenceId = (int) database.sequenceDao().insert(otherSequence);

        try (ActivityScenario<AddSequenceActivity> scenario =  launchEditSequence(otherSequenceId)) {
            waitForActivityToFinish(scenario);
        }

        Sequence unchangedSequence = database.sequenceDao().getSequenceById(otherSequenceId);

        assertNotNull(unchangedSequence);

        assertEquals("Other Scene Sequence", unchangedSequence.getName());
        assertEquals("Should remain unchanged", unchangedSequence.getDescription());
        assertEquals(otherSceneId, unchangedSequence.getSceneId());
    }

    private void waitForActivityToFinish(ActivityScenario<AddSequenceActivity> scenario) {
        long timeout = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < timeout) {
            if (scenario.getState() == Lifecycle.State.DESTROYED) {
                return;
            }

            SystemClock.sleep(50);
        }

        fail("Activity did not finish after attempting to edit a sequence from another scene.");
    }
}