package com.example.choreoforge.scene;

import android.app.AlertDialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.MainActivity;
import com.example.choreoforge.database.ChoreoAction;
import com.example.choreoforge.database.ChoreoRow;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ActionEntryDialogTest {

    private ActivityScenario<MainActivity> scenario;
    private ActionEntryDialog dialog;
    private List<Combatant> combatants;
    private List<MovementTemplate> templates;
    private AtomicReference<ActionEntryData> savedData;
    private AtomicBoolean dismissed;
    private AtomicBoolean saveCalled;
    private AtomicBoolean updateCalled;

    @Before
    public void setUp() {
        scenario = ActivityScenario.launch(MainActivity.class);
        combatants = new ArrayList<>();

        Combatant first = new Combatant(1, "A", "CFTEST_Alice", 0);
        Combatant second = new Combatant(1, "B", "CFTEST_Bob", 1);

        setCombatantId(first, 101);
        setCombatantId(second, 102);

        combatants.add(first);
        combatants.add(second);

        templates = new ArrayList<>();

        savedData = new AtomicReference<>();
        dismissed = new AtomicBoolean(false);
        saveCalled = new AtomicBoolean(false);
        updateCalled = new AtomicBoolean(false);
    }

    @After
    public void tearDown() {
        if (scenario != null) scenario.close();
    }

    private void setCombatantId(Combatant combatant, int id) {
        try {
            Field field = Combatant.class.getDeclaredField("combatantId");

            field.setAccessible(true);
            field.setInt(combatant, id);
        } catch (Exception e) {
            throw new AssertionError("Unable to assign test combatant ID", e);
        }
    }

    private ActionEntryDialog.Listener createListener() {
        return new ActionEntryDialog.Listener() {
            @Override
            public void onLoadResponses(MovementTemplate source, ActionEntryDialog.ResponseCallback callback) {
                callback.onLoaded(new ArrayList<>());
            }

            @Override
            public void onSaveAction(ActionEntryData data, boolean nextAction, ActionEntryDialog.SaveCallback callback) {
                savedData.set(data);
                saveCalled.set(true);

                callback.onComplete(true, null);
            }

            @Override
            public void onUpdateAction(ActionEntryData data, ChoreoRow row, List<ChoreoAction> actions, ActionEntryDialog.SaveCallback callback) {
                savedData.set(data);
                updateCalled.set(true);

                callback.onComplete(true, null);
            }

            @Override
            public void onDismiss() {
                dismissed.set(true);
            }
        };
    }

    private void showDialog() {
        scenario.onActivity(activity -> {
            dialog = new ActionEntryDialog(activity, combatants, templates, createListener());

            dialog.show();
        });
    }

    private AlertDialog getDialog() {
        try {
            Field field = ActionEntryDialog.class.getDeclaredField("dialog");

            field.setAccessible(true);

            return (AlertDialog) field.get(dialog);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private void clickDialogButton(String buttonText) {
        scenario.onActivity(activity -> {
            AlertDialog activeDialog = getDialog();

            assertNotNull(activeDialog);

            Button button = findButton(activeDialog.getWindow().getDecorView(), buttonText );

            assertNotNull("Button not found: " + buttonText, button);

            assertTrue("Button is disabled: " + buttonText, button.isEnabled());

            button.performClick();
        });
    }

    private Button findButton(View view, String text) {
        if (view instanceof Button && text.contentEquals(((Button) view).getText())) {
            return (Button) view;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                Button result = findButton(group.getChildAt(i), text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private View findView(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                View result = findView(group.getChildAt(i), text);

                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private CheckBox findCheckbox(View view, String text) {
        if (view instanceof CheckBox && text.contentEquals(((CheckBox) view).getText())) {
            return (android.widget.CheckBox) view;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                CheckBox result = findCheckbox(group.getChildAt(i), text);

                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private void clickCheckbox() {
        scenario.onActivity(activity -> {
            CheckBox checkbox = findCheckbox(Objects.requireNonNull(getDialog().getWindow()).getDecorView(),
                    "All combatants");

            assertNotNull("Checkbox not found: " + "All combatants", checkbox);

            assertTrue(checkbox.isEnabled());

            checkbox.performClick();
        });
    }

    private AutoCompleteTextView findActionInput() {
        return findInputByHint(Objects.requireNonNull(getDialog().getWindow()).getDecorView(),
                "Enter or select a movement...");
    }

    private AutoCompleteTextView findResponseInput() {
        return findInputByHint(Objects.requireNonNull(getDialog().getWindow()).getDecorView(),
                "Enter or select a response...");
    }

    private AutoCompleteTextView findInputByHint(View view, String hint) {
        if (view instanceof AutoCompleteTextView) {
            AutoCompleteTextView input = (AutoCompleteTextView) view;

            if (hint.contentEquals(input.getHint())) {
                return input;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                AutoCompleteTextView result =
                        findInputByHint(group.getChildAt(i), hint);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    @Test
    public void dialogDisplaysMainSectionsAndControls() {
        showDialog();

        scenario.onActivity(activity -> {
            AlertDialog activeDialog = getDialog();

            assertNotNull(activeDialog);
            assertTrue(activeDialog.isShowing());

            View decor = Objects.requireNonNull(activeDialog.getWindow()).getDecorView();

            assertNotNull(findButton(decor, "Save Action"));
            assertNotNull(findButton(decor, "Next Action"));
            assertNotNull(findButton(decor, "Cancel"));

            assertNotNull(findView(decor, "AGGRESSOR"));
            assertNotNull(findView(decor, "DEFENDERS"));
            assertNotNull(findView(decor, "All combatants"));
            assertNotNull(findView(decor, "RESPONSES"));
        });
    }

    @Test
    public void savingWithoutActionDoesNotCallSaveListener() {
        showDialog();

        clickDialogButton("Save Action");

        scenario.onActivity(activity -> {
            assertFalse(saveCalled.get());
            assertFalse(dismissed.get());

            assertTrue(getDialog().isShowing());

            AutoCompleteTextView actionInput = findActionInput();

            assertNotNull(actionInput);
            assertNotNull(actionInput.getError());

            assertEquals(
                    "Enter an action.",
                    actionInput.getError().toString()
            );
        });
    }

    @Test
    public void savingActionPassesAggressorAndSelectedDefenderToListener() {
        showDialog();

        clickCheckbox();

        scenario.onActivity(activity -> {
            AutoCompleteTextView actionInput = findActionInput();
            AutoCompleteTextView responseInput = findResponseInput();

            assertNotNull("Aggressor action input not found.", actionInput);
            assertNotNull("Defender response input not found.", responseInput);

            actionInput.setText("CFTEST_Cut 1", false);
            responseInput.setText("CFTEST_Parry 1", false);
        });

        clickDialogButton("Save Action");

        scenario.onActivity(activity -> {
            assertTrue("Save listener was not called.", saveCalled.get());

            assertNotNull(savedData.get());

            assertEquals("CFTEST_Cut 1", savedData.get().actionName);
            assertEquals(combatants.get(0), savedData.get().aggressor);

            assertEquals(1, savedData.get().responses.size());

            assertEquals("CFTEST_Parry 1", savedData.get().responses.get(0).responseName);

            assertEquals(combatants.get(1), savedData.get().responses.get(0).defender);

            assertTrue(dismissed.get());
        });
    }

    private void findInputs(View view, List<AutoCompleteTextView> inputs) {
        if (view instanceof AutoCompleteTextView) {
            inputs.add((AutoCompleteTextView) view);
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                findInputs(group.getChildAt(i), inputs);
            }
        }
    }

    @Test
    public void selectingAllTargetsExcludesAggressor() {
        showDialog();

        clickCheckbox();

        scenario.onActivity(activity -> {
            View decor = Objects.requireNonNull(getDialog().getWindow()).getDecorView();

            android.widget.CheckBox aggressor = findCheckbox(decor, "A - CFTEST_Alice");
            android.widget.CheckBox defender = findCheckbox(decor, "B - CFTEST_Bob");

            assertNotNull(aggressor);
            assertNotNull(defender);

            assertFalse(aggressor.isChecked());

            assertTrue(defender.isChecked());
        });
    }

    @Test
    public void cancelingDialogTriggersDismissCallback() {
        showDialog();

        clickDialogButton("Cancel");

        scenario.onActivity(activity -> assertTrue(dismissed.get()));
    }
}