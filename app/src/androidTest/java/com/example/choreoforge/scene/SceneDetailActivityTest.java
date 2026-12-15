package com.example.choreoforge.scene;

import static androidx.test.espresso.Espresso.onView;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SceneDetailActivityTest {
    private ChoreoForgeDatabase getDatabase() {
        return DatabaseProvider.getDatabase(ApplicationProvider.getApplicationContext());
    }

    private int createScene(String suffix, String description, int fighters, String weapons) {
        Scene scene = new Scene("CFTEST_Scene_" + suffix, description, fighters, weapons);

        return (int) getDatabase().sceneDao().insert(scene);
    }

    private int createSequence(int sceneId, String suffix, String description, int position) {
        Sequence sequence = new Sequence(sceneId, "CFTEST_Sequence_" + suffix, description, position);

        return (int) getDatabase().sequenceDao().insert(sequence);
    }

    private ActivityScenario<SceneDetailActivity> launchActivity(int sceneId) {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), SceneDetailActivity.class);

        intent.putExtra("sceneId", sceneId);

        return ActivityScenario.launch(intent);
    }

    private void waitForSceneContent(ActivityScenario<SceneDetailActivity> scenario, String expectedName,
                                     int expectedSequenceCount) throws InterruptedException {
        long timeout = System.currentTimeMillis() + 10000;
        boolean[] loaded = {false};

        while (System.currentTimeMillis() < timeout && !loaded[0]) {
            scenario.onActivity(activity -> {
                TextView name = activity.findViewById(R.id.sceneDetailName);
                LinearLayout container = activity.findViewById(R.id.sequenceListContainer);

                loaded[0] = name != null && container != null
                        && expectedName.contentEquals(name.getText())
                        && container.getChildCount() == expectedSequenceCount;
            });
            if (!loaded[0]) {
                Thread.sleep(100);
            }
        }
        assertTrue("Scene content did not load. Expected scene: " + expectedName
                + ", sequences: " + expectedSequenceCount, loaded[0]);
    }

    @Test
    public void displaysSceneInformation() throws InterruptedException {
        int sceneId = createScene("Display", "CFTEST_SceneDescription", 3, "Rapier and dagger");
        try (ActivityScenario<SceneDetailActivity> scenario = launchActivity(sceneId)) {
            waitForSceneContent(scenario, "CFTEST_Scene_Display", 1);

            scenario.onActivity(activity -> {
                TextView name = activity.findViewById(R.id.sceneDetailName);
                TextView description = activity.findViewById(R.id.sceneDetailDescription);
                TextView combatants = activity.findViewById(R.id.sceneCombatantInfo);

                assertNotNull(name);
                assertNotNull(description);
                assertNotNull(combatants);

                assertEquals("CFTEST_Scene_Display", name.getText().toString());
                assertEquals("CFTEST_SceneDescription", description.getText().toString());
                assertEquals("Combatants: 3 | Rapier and dagger", combatants.getText().toString());
            });
        }
    }

    @Test
    public void displaysEmptyMessageWhenSceneHasNoSequences() throws InterruptedException {
        int sceneId = createScene("Empty", "No sequences", 2, "Unarmed");
        try (ActivityScenario<SceneDetailActivity> scenario = launchActivity(sceneId)) {
            waitForSceneContent(scenario, "CFTEST_Scene_Empty", 1);

            scenario.onActivity(activity -> {
                LinearLayout container = activity.findViewById(R.id.sequenceListContainer);

                assertNotNull(container);

                TextView message = (TextView) container.getChildAt(0);

                assertTrue(message.getText().toString().contains("No sequences have been created yet."));
                assertTrue(message.getText().toString().contains("Open Choreography"));
            });
        }
    }

    @Test
    public void displaysSequencesForScene() throws InterruptedException {
        int sceneId = createScene("WithSequences", "Sequence test", 2, "Rapier");

        createSequence(sceneId, "First", "CFTEST_FirstDescription", 0);
        createSequence(sceneId, "Second", "CFTEST_SecondDescription", 1);

        try (ActivityScenario<SceneDetailActivity> scenario = launchActivity(sceneId)) {
            waitForSceneContent(scenario, "CFTEST_Scene_WithSequences", 2);

            scenario.onActivity(activity -> {
                LinearLayout container = activity.findViewById(R.id.sequenceListContainer);
                LinearLayout first = (LinearLayout) container.getChildAt(0);
                LinearLayout second = (LinearLayout) container.getChildAt(1);

                assertEquals("CFTEST_Sequence_First", ((TextView) first.getChildAt(0)).getText().toString());
                assertEquals("CFTEST_FirstDescription", ((TextView) first.getChildAt(1)).getText().toString());
                assertEquals("CFTEST_Sequence_Second", ((TextView) second.getChildAt(0)).getText().toString());
                assertEquals("CFTEST_SecondDescription", ((TextView) second.getChildAt(1)).getText().toString());
            });
        }
    }

    @Test
    public void hidesSequenceDescriptionWhenBlank() throws InterruptedException {
        int sceneId = createScene("BlankDescription", "Description test", 2, "Unarmed");

        createSequence(sceneId, "Blank", "   ", 0);

        try (ActivityScenario<SceneDetailActivity> scenario = launchActivity(sceneId)) {
            waitForSceneContent(scenario, "CFTEST_Scene_BlankDescription", 1);

            scenario.onActivity(activity -> {
                LinearLayout container = activity.findViewById(R.id.sequenceListContainer);
                LinearLayout item = (LinearLayout) container.getChildAt(0);

                assertEquals(2, item.getChildCount());
                assertEquals("CFTEST_Sequence_Blank", ((TextView) item.getChildAt(0)).getText().toString());
                assertEquals("View sequence  →", ((TextView) item.getChildAt(1)).getText().toString());
            });
        }
    }

    @Test
    public void exportButtonDisplaysExportOptions() throws InterruptedException {
        int sceneId = createScene("ExportOptions", "Export test", 2, "Longsword");

        try (ActivityScenario<SceneDetailActivity> scenario = launchActivity(sceneId)) {
            waitForSceneContent(scenario, "CFTEST_Scene_ExportOptions", 1);

            onView(ViewMatchers.withId(R.id.btnExportScene)).perform(ViewActions.click());
            onView(ViewMatchers.withText("Export Entire Scene"))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

            onView(ViewMatchers.withText("PDF Document"))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

            onView(ViewMatchers.withText("Excel Spreadsheet (.xlsx)"))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

            onView(ViewMatchers.withText("Cancel"))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .perform(ViewActions.click());
        }
    }

    @Test
    public void invalidSceneIdFinishesActivity() {
        try (ActivityScenario<SceneDetailActivity> scenario = launchActivity(-1)) {
            scenario.moveToState(Lifecycle.State.DESTROYED);
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }
}