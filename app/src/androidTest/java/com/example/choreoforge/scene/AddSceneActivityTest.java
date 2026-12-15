package com.example.choreoforge.scene;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class AddSceneActivityTest {

    private ChoreoForgeDatabase getDatabase() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        return DatabaseProvider.getDatabase(context);
    }

    private ActivityScenario<AddSceneActivity> launchActivity() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        Intent intent = new Intent(context, AddSceneActivity.class);

        return ActivityScenario.launch(intent);
    }

    private void enterSceneDetails(ActivityScenario<AddSceneActivity> scenario, String name,
                                   String description, String fighters, String weapon) {
        scenario.onActivity(activity -> {
            ((EditText) activity.findViewById(R.id.inputSceneName)).setText(name);
            ((EditText) activity.findViewById(R.id.inputSceneDescription)).setText(description);
            ((EditText) activity.findViewById(R.id.inputNumberOfFighters)).setText(fighters);
            ((EditText) activity.findViewById(R.id.inputWeaponClassification)).setText(weapon);
        });
    }

    private void clickSave(ActivityScenario<AddSceneActivity> scenario) {
        scenario.onActivity(activity ->
                activity.findViewById(R.id.btnSaveScene).performClick());
    }

    private int findSceneId(String name) {
        try (Cursor cursor = getDatabase().getOpenHelper().getReadableDatabase().query(
                "SELECT sceneId FROM scenes WHERE name = ? ORDER BY sceneId DESC LIMIT 1",
                new Object[]{name}
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : -1;
        }
    }

    private int waitForScene(String name) throws InterruptedException {
        long timeout = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < timeout) {
            int sceneId = findSceneId(name);

            if (sceneId != -1) {
                return sceneId;
            }

            Thread.sleep(100);
        }

        return -1;
    }

    @Test
    public void activityDisplaysSceneForm() {
        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            scenario.onActivity(activity -> {
                assertNotNull(activity.findViewById(R.id.sceneFormTitle));
                assertNotNull(activity.findViewById(R.id.inputSceneName));
                assertNotNull(activity.findViewById(R.id.inputSceneDescription));
                assertNotNull(activity.findViewById(R.id.inputNumberOfFighters));
                assertNotNull(activity.findViewById(R.id.inputWeaponClassification));
                assertNotNull(activity.findViewById(R.id.btnSaveScene));
                assertNotNull(activity.findViewById(R.id.btnCancelScene));

                assertEquals("Add Scene",
                        ((android.widget.TextView) activity.findViewById(R.id.sceneFormTitle))
                                .getText().toString());
            });
        }
    }

    @Test
    public void savingWithoutSceneNameShowsValidationError() {
        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            enterSceneDetails(scenario, "", "Test description", "2", "Unarmed");

            clickSave(scenario);

            scenario.onActivity(activity -> {
                EditText nameInput = activity.findViewById(R.id.inputSceneName);

                assertEquals("Scene name is required", nameInput.getError());

                assertTrue(activity.findViewById(R.id.btnSaveScene).isEnabled());
            });
        }
    }

    @Test
    public void savingWithoutFighterCountShowsValidationError() {
        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            enterSceneDetails(scenario, "CFTEST_Validation", "Test description", "", "Unarmed");

            clickSave(scenario);

            scenario.onActivity(activity -> {
                EditText fighterInput = activity.findViewById(R.id.inputNumberOfFighters);

                assertEquals("Enter the number of combatants", fighterInput.getError());
            });
        }
    }

    @Test
    public void savingWithInvalidFighterCountShowsValidationError() {
        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            enterSceneDetails(scenario, "CFTEST_InvalidCount", "Test description", "0", "Unarmed");

            clickSave(scenario);

            scenario.onActivity(activity -> {
                EditText fighterInput = activity.findViewById(R.id.inputNumberOfFighters);

                assertEquals("There must be at least one combatant", fighterInput.getError());
            });
        }
    }

    @Test
    public void savingWithoutWeaponClassificationShowsValidationError() {
        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            enterSceneDetails(scenario, "CFTEST_NoWeapon", "Test description", "2", "");

            clickSave(scenario);

            scenario.onActivity(activity -> {
                EditText weaponInput = activity.findViewById(R.id.inputWeaponClassification);

                assertEquals("Weapon classification is required", weaponInput.getError());
            });
        }
    }

    @Test
    public void savingNewSceneCreatesSceneAndCombatants() throws InterruptedException {
        String name = "CFTEST_NewScene_" + System.currentTimeMillis();

        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            enterSceneDetails(scenario, name, "Test scene description", "3", "Rapier");

            clickSave(scenario);

            int sceneId = waitForScene(name);

            assertNotEquals(-1, sceneId);

            Scene savedScene = getDatabase().sceneDao().getSceneById(sceneId);

            assertNotNull(savedScene);

            assertEquals(name, savedScene.getName());
            assertEquals("Test scene description", savedScene.getDescription());
            assertEquals(3, savedScene.getNumberOfFighters());
            assertEquals("Rapier", savedScene.getWeaponClassification());

            List<Combatant> combatants = getDatabase().combatantDao().getCombatantsForScene(sceneId);

            assertEquals(3, combatants.size());
            assertEquals("A", combatants.get(0).getLetter());
            assertEquals("Combatant A", combatants.get(0).getName());
            assertEquals("B", combatants.get(1).getLetter());
            assertEquals("Combatant B", combatants.get(1).getName());
            assertEquals("C", combatants.get(2).getLetter());
            assertEquals("Combatant C", combatants.get(2).getName());
        }
    }

    @Test
    public void editingSceneUpdatesItsDetailsAndAddsMissingCombatants() throws InterruptedException {
        String originalName = "CFTEST_Original_" + System.currentTimeMillis();
        String updatedName = "CFTEST_Updated_" + System.currentTimeMillis();

        Scene original = new Scene(originalName, "Original description", 1, "Unarmed");

        int sceneId = (int) getDatabase().sceneDao().insert(original);

        Intent intent = new Intent(
                InstrumentationRegistry.getInstrumentation().getTargetContext(),
                AddSceneActivity.class
        );

        intent.putExtra("sceneId", sceneId);

        try (ActivityScenario<AddSceneActivity> scenario = ActivityScenario.launch(intent)) {
            long timeout = System.currentTimeMillis() + 5000;
            boolean loaded = false;

            while (System.currentTimeMillis() < timeout) {
                final boolean[] fieldsLoaded = {false};

                scenario.onActivity(activity -> {
                    EditText nameInput = activity.findViewById(R.id.inputSceneName);
                    fieldsLoaded[0] = nameInput.getText().toString().equals(originalName);
                });

                if (fieldsLoaded[0]) {
                    loaded = true;
                    break;
                }

                Thread.sleep(100);
            }

            assertTrue("Existing scene details did not load", loaded);

            enterSceneDetails(scenario, updatedName, "Updated description", "3", "Rapier and Dagger");
            clickSave(scenario);

            long saveTimeout = System.currentTimeMillis() + 5000;
            Scene updatedScene = null;

            while (System.currentTimeMillis() < saveTimeout) {
                updatedScene = getDatabase().sceneDao().getSceneById(sceneId);

                if (updatedScene != null && updatedName.equals(updatedScene.getName())) {
                    break;
                }

                Thread.sleep(100);
            }

            assertNotNull(updatedScene);

            assertEquals(updatedName, updatedScene.getName());
            assertEquals("Updated description", updatedScene.getDescription());
            assertEquals(3, updatedScene.getNumberOfFighters());
            assertEquals("Rapier and Dagger", updatedScene.getWeaponClassification());

            List<Combatant> combatants = getDatabase().combatantDao().getCombatantsForScene(sceneId);

            assertEquals(3, combatants.size());
            assertEquals("A", combatants.get(0).getLetter());
            assertEquals("B", combatants.get(1).getLetter());
            assertEquals("C", combatants.get(2).getLetter());
        }
    }

    @Test
    public void cancelButtonClosesActivity() {
        try (ActivityScenario<AddSceneActivity> scenario = launchActivity()) {
            scenario.onActivity(activity ->
                    activity.findViewById(R.id.btnCancelScene).performClick());

            scenario.onActivity(activity -> assertTrue(activity.isFinishing()));
        }
    }
}