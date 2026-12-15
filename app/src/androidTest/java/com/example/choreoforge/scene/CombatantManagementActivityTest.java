package com.example.choreoforge.scene;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.Objects;

@RunWith(AndroidJUnit4.class)
public class CombatantManagementActivityTest {
    private ChoreoForgeDatabase getDatabase() {
        return DatabaseProvider.getDatabase(ApplicationProvider.getApplicationContext());
    }

    private int createScene(String name, int fighterCount) {
        Scene scene = new Scene(name, "CFTEST description", fighterCount,
                "Unarmed");
        int sceneId = (int) getDatabase().sceneDao().insert(scene);

        for (int i = 0; i < fighterCount; i++) {
            String letter = String.valueOf((char) ('A' + i));

            getDatabase().combatantDao().insert(new Combatant(sceneId, letter,
                    "CFTEST_Combatant_" + letter, "Unarmed", i));
        }

        return sceneId;
    }

    private ActivityScenario<CombatantManagementActivity> launchActivity(int sceneId) {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), CombatantManagementActivity.class);

        intent.putExtra("sceneId", sceneId);

        return ActivityScenario.launch(intent);
    }

    private boolean waitForCondition(Check check) throws InterruptedException {
        long end = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < end) {
            if (check.check()) {
                return true;
            }

            Thread.sleep(50);
        }

        return check.check();
    }

    private interface Check {
        boolean check();
    }

    private LinearLayout getRow(CombatantManagementActivity activity, String letter) {
        LinearLayout container = activity.findViewById(R.id.combatantContainer);
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);

            if (child instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) child;

                if (row.getChildCount() >= 3 && row.getChildAt(0) instanceof TextView) {
                    if (letter.equals(((TextView) row.getChildAt(0)).getText().toString())) {
                        return row;
                    }
                }
            }
        }

        return null;
    }

    private void setCombatantFields(ActivityScenario<CombatantManagementActivity> scenario, String letter, String name, String weapon) {
        scenario.onActivity(activity -> {
            LinearLayout row = getRow(activity, letter);

            assertNotNull(row);

            ((EditText) row.getChildAt(1)).setText(name);
            ((EditText) row.getChildAt(2)).setText(weapon);
        });
    }

    @Test
    public void displaysExistingCombatants() throws InterruptedException {
        int sceneId = createScene("CFTEST_Display_" + System.currentTimeMillis(), 2);
        try (ActivityScenario<CombatantManagementActivity> scenario = launchActivity(sceneId)) {
            assertTrue(waitForCondition(() -> {
                List<Combatant> combatants = getDatabase().combatantDao().getCombatantsForScene(sceneId);

                return combatants.size() == 2;
            }));
            scenario.onActivity(activity -> {

                assertNotNull(getRow(activity, "A"));
                assertNotNull(getRow(activity, "B"));

                assertEquals("CFTEST_Combatant_A", ((EditText)
                        Objects.requireNonNull(getRow(activity, "A")).getChildAt(1))
                        .getText().toString());
                assertEquals("CFTEST_Combatant_B", ((EditText)
                        Objects.requireNonNull(getRow(activity, "B")).getChildAt(1))
                        .getText().toString());
            });
        }
    }

    @Test
    public void savesEditedCombatantNameAndWeapon() throws InterruptedException {
        int sceneId = createScene("CFTEST_Edit_" + System.currentTimeMillis(), 2);

        try (ActivityScenario<CombatantManagementActivity> scenario = launchActivity(sceneId)) {
            assertTrue(waitForCondition(() -> {
                final boolean[] found = {false};

                scenario.onActivity(activity -> found[0] = getRow(activity, "A") != null);

                return found[0];
            }));
            setCombatantFields(scenario, "A", "CFTEST_Alice", "Rapier");

            scenario.onActivity(activity -> activity.findViewById(R.id.btnSaveCombatants).performClick());

            assertTrue(waitForCondition(() -> {
                Combatant combatant = getDatabase().combatantDao().getCombatantsForScene(sceneId).get(0);

                return "CFTEST_Alice".equals(combatant.getName()) && "Rapier".equals(combatant.getWeaponClassification());
            }));

            Combatant saved = getDatabase().combatantDao().getCombatantsForScene(sceneId).get(0);

            assertEquals("CFTEST_Alice", saved.getName());
            assertEquals("Rapier", saved.getWeaponClassification());
        }
    }

    @Test
    public void addsCombatantWithNextAvailableLetter() throws InterruptedException {
        int sceneId = createScene("CFTEST_Add_" + System.currentTimeMillis(), 2);

        try (ActivityScenario<CombatantManagementActivity> scenario = launchActivity(sceneId)) {
            assertTrue(waitForCondition(() -> {
                final boolean[] found = {false};

                scenario.onActivity(activity -> found[0] = getRow(activity, "B") != null);

                return found[0];
            }));
            scenario.onActivity(activity -> activity.findViewById(R.id.btnAddCombatant).performClick());

            assertTrue(waitForCondition(() -> getDatabase().combatantDao().getCombatantsForScene(sceneId).size() == 3));

            List<Combatant> combatants = getDatabase().combatantDao().getCombatantsForScene(sceneId);

            assertEquals("C", combatants.get(2).getLetter());
            assertEquals("Combatant C", combatants.get(2).getName());
            assertEquals("Unarmed", combatants.get(2).getWeaponClassification());

            scenario.onActivity(activity -> assertNotNull(getRow(activity, "C")));
        }
    }

    @Test
    public void deletesCombatantWithoutChoreographyActions() throws InterruptedException {
        int sceneId = createScene("CFTEST_Delete_" + System.currentTimeMillis(), 2);

        try (ActivityScenario<CombatantManagementActivity> scenario = launchActivity(sceneId)) {
            assertTrue(waitForCondition(() -> {
                final boolean[] found = {false};

                scenario.onActivity(activity -> {
                    LinearLayout row = getRow(activity, "A");

                    found[0] = row != null && row.getChildCount() == 4;
                });

                return found[0];
            }));

            scenario.onActivity(activity -> {
                LinearLayout row = getRow(activity, "A");

                assertNotNull(row);

                ImageButton deleteButton = (ImageButton) row.getChildAt(3);

                deleteButton.performClick();
            });

            onView(withText("Delete")).inRoot(isDialog()).perform(click());

            assertTrue(waitForCondition(() -> getDatabase().combatantDao().getCombatantsForScene(sceneId).size() == 1));

            List<Combatant> remaining = getDatabase().combatantDao().getCombatantsForScene(sceneId);

            assertEquals(1, remaining.size());
            assertEquals("B", remaining.get(0).getLetter());

            Scene scene = getDatabase().sceneDao().getSceneById(sceneId);

            assertEquals(1, scene.getNumberOfFighters());
        }
    }

    @Test
    public void emptyNameAndWeaponUseDefaultValues() throws InterruptedException {
        int sceneId = createScene("CFTEST_Defaults_" + System.currentTimeMillis(), 2);

        try (ActivityScenario<CombatantManagementActivity> scenario = launchActivity(sceneId)) {
            assertTrue(waitForCondition(() -> {
                final boolean[] found = {false};

                scenario.onActivity(activity -> found[0] = getRow(activity, "A") != null);

                return found[0];
            }));

            setCombatantFields(scenario, "A", "", "");

            scenario.onActivity(activity -> activity.findViewById(R.id.btnSaveCombatants).performClick());

            assertTrue(waitForCondition(() -> {
                Combatant combatant = getDatabase().combatantDao().getCombatantsForScene(sceneId).get(0);

                return "Combatant A".equals(combatant.getName())
                        && "Unspecified".equals(combatant.getWeaponClassification());
            }));

            Combatant saved = getDatabase().combatantDao().getCombatantsForScene(sceneId).get(0);

            assertEquals("Combatant A", saved.getName());
            assertEquals("Unspecified", saved.getWeaponClassification());
        }
    }

    @Test
    public void backButtonClosesActivity() {
        int sceneId = createScene("CFTEST_Back_" + System.currentTimeMillis(), 1);

        try (ActivityScenario<CombatantManagementActivity> scenario = launchActivity(sceneId)) {
            scenario.onActivity(activity ->
                    ((ImageButton) activity.findViewById(R.id.btnBack)).performClick());

            assertTrue(waitForConditionUnchecked(scenario));
        }
    }

    private boolean waitForConditionUnchecked(ActivityScenario<CombatantManagementActivity> scenario) {
        try {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }

        final boolean[] finishing = {false};

        scenario.onActivity(activity -> finishing[0] = activity.isFinishing());

        return finishing[0];
    }
}