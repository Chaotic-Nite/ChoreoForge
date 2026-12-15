package com.example.choreoforge.scene;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ChoreographyEditorActivityTest {

    private ChoreoForgeDatabase getDatabase() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        return DatabaseProvider.getDatabase(context);
    }

    private int createScene(String name, int fighterCount) {
        Scene scene = new Scene(name, "CFTEST choreography editor scene",
                fighterCount, "Unarmed");

        return (int) getDatabase().sceneDao().insert(scene);
    }

    private ActivityScenario<ChoreographyEditorActivity> launchEditor(int sceneId) {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, ChoreographyEditorActivity.class);

        intent.putExtra("sceneId", sceneId);

        return ActivityScenario.launch(intent);
    }

    private boolean waitForCondition(Check condition) throws InterruptedException {
        long timeout = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < timeout) {
            if (condition.isSatisfied()) {
                return true;
            }

            Thread.sleep(100);
        }

        return false;
    }

    private interface Check {
        boolean isSatisfied();
    }

    private View findViewWithText(View view, String text) {
        if (view instanceof TextView) {
            if (text.equals(((TextView) view).getText().toString())) {
                return view;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                View result = findViewWithText(group.getChildAt(i), text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private Button findButton(View view, String text) {
        View result = findViewWithText(view, text);

        return result instanceof Button ? (Button) result : null;
    }

    private EditText findEditText(View view, String hint) {
        if (view instanceof EditText) {
            EditText editText = (EditText) view;

            if (editText.getHint() != null && hint.equals(editText.getHint().toString())) {
                return editText;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                EditText result = findEditText(group.getChildAt(i), hint);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private int getSequenceCount(int sceneId) {
        return getDatabase().sequenceDao().getSequencesForScene(sceneId).size();
    }

    @Test
    public void editorDisplaysSceneAndTable() throws InterruptedException {
        String sceneName = "CFTEST_EditorDisplay_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            assertTrue(waitForCondition(() -> {
                final boolean[] loaded = {false};

                scenario.onActivity(activity -> {
                    TextView title = activity.findViewById(R.id.editorSceneTitle);
                    ViewGroup table = activity.findViewById(R.id.choreographyTable);

                    loaded[0] = title != null && sceneName.contentEquals(title.getText())
                            && table != null && table.getChildCount() > 0;
                });

                return loaded[0];
            }));

            scenario.onActivity(activity -> {
                assertEquals(sceneName, ((TextView) activity.findViewById(R.id.editorSceneTitle)).getText().toString());

                assertNotNull(activity.findViewById(R.id.choreographyTable));

                assertTrue(activity.findViewById(R.id.btnAddCount).isEnabled());
                assertTrue(activity.findViewById(R.id.btnBreakSequence).isEnabled());
            });
        }
    }

    @Test
    public void loadingEditorCreatesMissingCombatantsAndInitialSequence() throws InterruptedException {
        String sceneName = "CFTEST_EditorSetup_" + System.currentTimeMillis();

        int sceneId = createScene(sceneName, 3);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            assertTrue(waitForCondition(() ->
                    getDatabase().combatantDao().getCombatantsForScene(sceneId).size() == 3
                            && getSequenceCount(sceneId) == 1));

            List<Combatant> combatants = getDatabase().combatantDao().getCombatantsForScene(sceneId);

            assertEquals(3, combatants.size());
            assertEquals("A", combatants.get(0).getLetter());
            assertEquals("B", combatants.get(1).getLetter());
            assertEquals("C", combatants.get(2).getLetter());

            List<Sequence> sequences = getDatabase().sequenceDao().getSequencesForScene(sceneId);

            assertEquals(1, sequences.size());
            assertEquals("Sequence 1", sequences.get(0).getName());
        }
    }

    @Test
    public void editingModeShowsEditorControls() {
        String sceneName = "CFTEST_EditMode_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            scenario.onActivity(activity -> {
                ImageButton editModeButton = activity.findViewById(R.id.btnEditMode);
                View controls = activity.findViewById(R.id.editorControls);

                assertEquals(View.GONE, controls.getVisibility());

                editModeButton.performClick();

                assertEquals(View.VISIBLE, controls.getVisibility());
                assertEquals("Finish editing", editModeButton.getContentDescription().toString());
            });
        }
    }

    @Test
    public void exitingEditingModeHidesEditorControls() {
        String sceneName = "CFTEST_ViewMode_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            scenario.onActivity(activity -> {
                ImageButton editModeButton = activity.findViewById(R.id.btnEditMode);
                View controls = activity.findViewById(R.id.editorControls);

                editModeButton.performClick();
                assertEquals(View.VISIBLE, controls.getVisibility());

                editModeButton.performClick();

                assertEquals(View.GONE, controls.getVisibility());
                assertEquals("Edit choreography", editModeButton.getContentDescription().toString());
            });
        }
    }

    @Test
    public void breakSequenceCreatesAnotherSequence() throws InterruptedException {
        String sceneName = "CFTEST_BreakSequence_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            assertTrue(waitForCondition(() -> getSequenceCount(sceneId) == 1));

            scenario.onActivity(activity -> activity.findViewById(R.id.btnBreakSequence).performClick());

            assertTrue(waitForCondition(() -> getSequenceCount(sceneId) == 2));

            List<Sequence> sequences = getDatabase().sequenceDao().getSequencesForScene(sceneId);

            assertEquals(2, sequences.size());
            assertEquals("Sequence 1", sequences.get(0).getName());
            assertEquals("Sequence 2", sequences.get(1).getName());
        }
    }

    @Test
    public void editingSequenceUpdatesItsDetails() throws InterruptedException {
        String sceneName = "CFTEST_EditSequence_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            assertTrue(waitForCondition(() -> getSequenceCount(sceneId) == 1));

            scenario.onActivity(activity ->
                    ((ImageButton) activity.findViewById(R.id.btnEditMode)).performClick());

            assertTrue(waitForCondition(() -> {
                final boolean[] found = {false};

                scenario.onActivity(activity -> {
                    View table = activity.findViewById(R.id.choreographyTable);

                    found[0] = findButton(table, "Edit") != null;
                });
                return found[0];
            }));

            scenario.onActivity(activity -> {
                View table = activity.findViewById(R.id.choreographyTable);

                Button editButton = findButton(table, "Edit");

                assertNotNull(editButton);

                editButton.performClick();
            });

            onView(withHint("Sequence name")).inRoot(isDialog())
                    .perform(replaceText("CFTEST_UpdatedSequence"), closeSoftKeyboard());

            onView(withHint("Description or notes")).inRoot(isDialog())
                    .perform(replaceText("Updated sequence notes"), closeSoftKeyboard());

            onView(withText("Save")).inRoot(isDialog()).perform(click());

            assertTrue(waitForCondition(() -> {
                Sequence sequence = getDatabase().sequenceDao().getSequencesForScene(sceneId).get(0);

                return "CFTEST_UpdatedSequence".equals(sequence.getName())
                        && "Updated sequence notes".equals(sequence.getDescription());
            }));

            Sequence updated = getDatabase().sequenceDao().getSequencesForScene(sceneId).get(0);

            assertEquals("CFTEST_UpdatedSequence", updated.getName());
            assertEquals("Updated sequence notes", updated.getDescription());
        }
    }

    @Test
    public void deletingSequenceRemovesItAndItsRows() throws InterruptedException {
        String sceneName = "CFTEST_DeleteSequence_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            assertTrue(waitForCondition(() -> getSequenceCount(sceneId) == 1));

            scenario.onActivity(activity ->
                    activity.findViewById(R.id.btnBreakSequence).performClick());

            assertTrue(waitForCondition(() -> getSequenceCount(sceneId) == 2));

            scenario.onActivity(activity ->
                    ((ImageButton) activity.findViewById(R.id.btnEditMode)).performClick());

            assertTrue(waitForCondition(() -> {
                final boolean[] found = {false};

                scenario.onActivity(activity -> {
                    View table = activity.findViewById(R.id.choreographyTable);

                    found[0] = findButton(table, "Delete") != null;
                });

                return found[0];
            }));

            scenario.onActivity(activity -> {
                View table = activity.findViewById(R.id.choreographyTable);

                Button deleteButton = findButton(table, "Delete");

                assertNotNull(deleteButton);

                deleteButton.performClick();
            });

            onView(withText("Delete")).inRoot(isDialog()).perform(click());

            assertTrue(waitForCondition(() -> getSequenceCount(sceneId) == 1));

            List<Sequence> remaining = getDatabase().sequenceDao().getSequencesForScene(sceneId);

            assertEquals(1, remaining.size());
            assertEquals("Sequence 2", remaining.get(0).getName());
        }
    }

    @Test
    public void backButtonFinishesEditor() {
        String sceneName = "CFTEST_Back_" + System.currentTimeMillis();
        int sceneId = createScene(sceneName, 2);

        try (ActivityScenario<ChoreographyEditorActivity> scenario = launchEditor(sceneId)) {
            scenario.onActivity(activity ->
                    activity.findViewById(R.id.btnBack).performClick());

            scenario.onActivity(activity -> assertTrue(activity.isFinishing()));
        }
    }
}