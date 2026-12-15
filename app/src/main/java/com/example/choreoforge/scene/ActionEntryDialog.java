package com.example.choreoforge.scene;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoAction;
import com.example.choreoforge.database.ChoreoRow;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.movement.MovementTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionEntryDialog {

    interface Listener {
        void onLoadResponses(MovementTemplate source, ResponseCallback callback);

        void onSaveAction(ActionEntryData data, boolean nextAction, SaveCallback callback);

        void onUpdateAction(ActionEntryData data, ChoreoRow row, List<ChoreoAction> existingActions, SaveCallback callback);

        void onDismiss();
    }

    public interface ResponseCallback {
        void onLoaded(List<MovementTemplate> suggestions);
    }

    public interface SaveCallback {
        void onComplete(boolean success, String errorMessage);
    }

    private final Context context;
    private final List<Combatant> combatants;
    private final List<MovementTemplate> templates;
    private final Listener listener;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private AlertDialog dialog;

    private Spinner aggressorSpinner;
    private AutoCompleteTextView aggressorActionInput;
    private EditText aggressorNotesInput;

    private CheckBox allTargetsCheckBox;

    private final Map<Integer, CheckBox> targetCheckBoxes = new HashMap<>();

    private final Map<Integer, ResponseField> responseFields = new HashMap<>();

    private LinearLayout responseContainer;

    private Button saveButton;
    private Button nextButton;
    private Button cancelButton;

    private boolean updatingTargets = false;
    private boolean saving = false;

    private boolean editingExistingAction;
    private final ChoreoRow existingRow;

    private List<ChoreoAction> existingActions = new ArrayList<>();

    private static final int AGGRESSOR_PANEL_WIDTH = 280;
    private static final int DEFENDER_PANEL_WIDTH = 340;

    public ActionEntryDialog(Context context, List<Combatant> combatants, List<MovementTemplate> templates,
                             Listener listener) {
        this(context, combatants, templates, listener, null, null);
    }

    public ActionEntryDialog(Context context, List<Combatant> combatants, List<MovementTemplate> templates,
                             Listener listener, ChoreoRow existingRow,List<ChoreoAction> existingActions) {
        this.context = context;
        this.combatants = combatants;
        this.templates = templates;
        this.listener = listener;

        this.editingExistingAction = existingRow != null && existingActions != null;
        this.existingRow = existingRow;
        this.existingActions = existingActions;
    }

    public void show() {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(8));
        root.setBackgroundColor(color(R.color.choreo_background));

        TextView title = new TextView(context);
        title.setText(editingExistingAction ? "Edit Choreography Action" : "Add Choreography Action");
        title.setTextSize(21);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(color(R.color.choreo_text));

        root.addView(title);

        TextView subtitle = new TextView(context);
        subtitle.setText(editingExistingAction ? "Update the action, targets, and responses for this count."
                : "Choose an aggressor, select targets, and document each response.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(color(R.color.choreo_muted));
        subtitle.setPadding(0, dp(4), 0, dp(14));

        root.addView(subtitle);

        ScrollView verticalScroll = new ScrollView(context);
        verticalScroll.setFillViewport(false);

        LinearLayout verticalContent = new LinearLayout(context);
        verticalContent.setOrientation(LinearLayout.VERTICAL);

        LinearLayout combatLayout = new LinearLayout(context);

        boolean isPortrait = context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;

        combatLayout.setOrientation(
                isPortrait ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL
        );

        combatLayout.setGravity(Gravity.TOP);

        int panelWidth = isPortrait ? ViewGroup.LayoutParams.MATCH_PARENT : dp(AGGRESSOR_PANEL_WIDTH);

        combatLayout.addView(
                createAggressorPanel(),
                new LinearLayout.LayoutParams(
                        panelWidth,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        TextView direction = new TextView(context);
        direction.setText(isPortrait ? "↓" : "→");
        direction.setTextSize(24);
        direction.setTextColor(color(R.color.choreo_purple));
        direction.setGravity(Gravity.CENTER);

        combatLayout.addView(
                direction,
                new LinearLayout.LayoutParams(
                        isPortrait ? ViewGroup.LayoutParams.MATCH_PARENT : dp(55),
                        dp(45)
                )
        );

        int defenderWidth = isPortrait ? ViewGroup.LayoutParams.MATCH_PARENT : dp(DEFENDER_PANEL_WIDTH);

        combatLayout.addView(
                createDefenderPanel(),
                new LinearLayout.LayoutParams(
                        defenderWidth,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        aggressorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!editingExistingAction && combatants.size() == 2) {
                    selectOtherCombatantAsDefender(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        if (isPortrait) {
            verticalContent.addView(
                    combatLayout,
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    )
            );
        } else {
            HorizontalScrollView horizontalScroll = new HorizontalScrollView(context);
            horizontalScroll.setFillViewport(false);
            horizontalScroll.setHorizontalScrollBarEnabled(true);
            horizontalScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

            horizontalScroll.addView(combatLayout);
            verticalContent.addView(horizontalScroll);
        }

        verticalScroll.addView(verticalContent);

        root.addView(
                verticalScroll,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        LinearLayout buttonRow = new LinearLayout(context);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setGravity(Gravity.CENTER);
        buttonRow.setPadding(0, dp(12), 0, 0);

        cancelButton = createDialogButton("Cancel", R.color.choreo_muted, R.color.choreo_card, R.color.choreo_border);
        nextButton = createDialogButton("Next Action", R.color.choreo_purple, R.color.choreo_lavender_border, R.color.choreo_purple);
        saveButton = createDialogButton( editingExistingAction ? "Save Changes" : "Save Action",
                android.R.color.white,
                R.color.choreo_purple,
                R.color.choreo_purple
        );

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                0,
                dp(46),
                1f
        );

        buttonParams.setMargins(dp(4), 0, dp(4), 0);

        buttonRow.addView(cancelButton, new LinearLayout.LayoutParams(buttonParams));
        buttonRow.addView(nextButton, new LinearLayout.LayoutParams(buttonParams));
        buttonRow.addView(saveButton, new LinearLayout.LayoutParams(buttonParams));

        root.addView(buttonRow);

        if (editingExistingAction) {
            nextButton.setVisibility(View.GONE);
        }

        dialog = new AlertDialog.Builder(context).setView(root).create();

        dialog.setOnDismissListener(d -> listener.onDismiss());

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        nextButton.setOnClickListener(v -> submitAction(true));
        saveButton.setOnClickListener(v -> submitAction(false));

        dialog.show();

        if (editingExistingAction) {
            populateExistingAction();
        }

        Window window = dialog.getWindow();

        if (window != null) {
            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            );

            DisplayMetrics metrics = context.getResources().getDisplayMetrics();

            int width = isPortrait ? metrics.widthPixels - dp(32) : WindowManager.LayoutParams.MATCH_PARENT;

            window.setLayout(width, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        dialog.setOnShowListener(d -> {
            saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            nextButton = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            cancelButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            saveButton.setTextColor(color(R.color.choreo_purple));
            cancelButton.setTextColor(color(R.color.choreo_muted));

            saveButton.setOnClickListener(v -> submitAction(false));

            if (editingExistingAction) {
                nextButton.setVisibility(View.GONE);
            } else {
                nextButton.setTextColor(color(R.color.choreo_purple));
                nextButton.setOnClickListener(v -> submitAction(true));
            }
        });

        dialog.show();

        if (editingExistingAction) {
            populateExistingAction();
        }
    }

    private LinearLayout createAggressorPanel() {
        LinearLayout panel = createPanel();

        addHeading(panel, "AGGRESSOR");
        addLabel(panel, "Performing combatant");

        aggressorSpinner = new Spinner(context);

        List<String> aggressorNames = new ArrayList<>();

        for (Combatant combatant : combatants) {
            aggressorNames.add(combatant.getLetter() + " - " + combatant.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_item,
                aggressorNames
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        aggressorSpinner.setAdapter(adapter);
        panel.addView(aggressorSpinner);
        addLabel(panel, "Action");

        aggressorActionInput = createAutoCompleteInput("Enter or select a movement...");

        List<String> templateNames = new ArrayList<>();

        for (MovementTemplate template : templates) {
            templateNames.add(template.getName());
        }

        ArrayAdapter<String> templateAdapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_dropdown_item_1line,
                templateNames
        );

        aggressorActionInput.setAdapter(templateAdapter);
        aggressorActionInput.setThreshold(1);

        panel.addView(aggressorActionInput);

        aggressorActionInput.setOnItemClickListener((parent, view, position, id) -> {

                    String selectedName = (String) parent.getItemAtPosition(position);

                    MovementTemplate selected = findTemplate(selectedName);

                    if (selected != null) {
                        boolean selectingTemplate = true;
                        loadResponses(selected);
                        selectingTemplate = false;
                    }
                }
        );
        addLabel(panel, "Action notes");
        aggressorNotesInput = createNotesInput("Optional instructions or notes...");

        panel.addView(aggressorNotesInput);

        return panel;
    }

    private LinearLayout createDefenderPanel() {
        LinearLayout panel = createPanel();

        addHeading(panel, "DEFENDERS");

        TextView instruction = new TextView(context);
        instruction.setText("Select who the action is directed towards. Responses are optional.");
        instruction.setTextSize(12);
        instruction.setTextColor(color(R.color.choreo_muted));

        panel.addView(instruction);

        allTargetsCheckBox = createTargetCheckBox("All combatants");

        panel.addView(allTargetsCheckBox);

        allTargetsCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (updatingTargets) return;

                    updatingTargets = true;

                    for (Map.Entry<Integer, CheckBox> entry : targetCheckBoxes.entrySet()) {
                        Combatant combatant = findCombatant(entry.getKey());

                        if (combatant != null && !isCurrentAggressor(combatant)) {
                            entry.getValue().setChecked(isChecked);
                        } else {
                            entry.getValue().setChecked(false);
                        }
                    }

                    updatingTargets = false;

                    rebuildResponses();
                }
        );

        addLabel(panel, "Combatants");

        for (Combatant combatant : combatants) {
            CheckBox checkBox = createTargetCheckBox(combatant.getLetter() + " - " + combatant.getName());

            targetCheckBoxes.put(combatant.getCombatantId(), checkBox);

            panel.addView(checkBox);

            checkBox.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {
                        if (updatingTargets) return;

                        updatingTargets = true;

                        if (isChecked && isCurrentAggressor(combatant)) {
                            checkBox.setChecked(false);
                        }

                        allTargetsCheckBox.setChecked(false);

                        updatingTargets = false;

                        rebuildResponses();
                    }
            );
        }

        addDivider(panel);

        addHeading(panel, "RESPONSES");

        responseContainer = new LinearLayout(context);
        responseContainer.setOrientation(LinearLayout.VERTICAL);

        panel.addView(responseContainer);

        return panel;
    }

    private void rebuildResponses() {
        Map<Integer, ResponseSnapshot> previous = new HashMap<>();

        for (Map.Entry<Integer, ResponseField> entry
                : responseFields.entrySet()) {

            ResponseField field = entry.getValue();

            previous.put(
                    entry.getKey(),
                    new ResponseSnapshot(
                            field.input.getText().toString(),
                            field.notes.getText().toString(),
                            field.templateId
                    )
            );
        }

        responseFields.clear();
        responseContainer.removeAllViews();

        List<Combatant> selectedTargets = getSelectedTargets();

        if (selectedTargets.isEmpty()) {
            TextView empty = new TextView(context);
            empty.setText("Select a defender to add a response.");
            empty.setTextSize(13);
            empty.setTextColor(color(R.color.choreo_muted));

            responseContainer.addView(empty);
            return;
        }

        for (Combatant defender : selectedTargets) {
            ResponseSnapshot snapshot = previous.get(defender.getCombatantId());

            ResponseField field = createResponseField(defender, snapshot);

            responseFields.put(defender.getCombatantId(), field);

            responseContainer.addView(field.card);

            MovementTemplate selected = findTemplate(aggressorActionInput.getText().toString());

            if (selected != null) {
                loadSuggestionsForField(selected, field);
            }
        }
    }

    private ResponseField createResponseField(
            Combatant defender,
            ResponseSnapshot snapshot
    ) {

        LinearLayout card = createCard();

        TextView heading = new TextView(context);
        heading.setText(defender.getLetter() + " - " + defender.getName());
        heading.setTextSize(14);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setTextColor(color(R.color.choreo_purple));

        card.addView(heading);

        TextView responseLabel = new TextView(context);
        responseLabel.setText("Response");
        responseLabel.setTextSize(12);
        responseLabel.setTextColor(color(R.color.choreo_muted));
        responseLabel.setPadding(0, dp(10), 0, dp(4));

        card.addView(responseLabel);

        AutoCompleteTextView responseInput = createAutoCompleteInput("Enter or select a response...");

        responseInput.setThreshold(1);

        if (snapshot != null) {
            responseInput.setText(snapshot.response);
        }

        card.addView(responseInput);

        TextView notesLabel = new TextView(context);
        notesLabel.setText("Notes");
        notesLabel.setTextSize(12);
        notesLabel.setTextColor(color(R.color.choreo_muted));
        notesLabel.setPadding(0, dp(8), 0, dp(4));

        card.addView(notesLabel);

        EditText notesInput = createNotesInput("Optional response notes...");

        if (snapshot != null) {
            notesInput.setText(snapshot.notes);
        }

        card.addView(notesInput);

        ResponseField field = new ResponseField(defender, card, responseInput, notesInput);

        if (snapshot != null) {
            field.templateId = snapshot.templateId;
        }

        responseInput.addTextChangedListener(new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {}

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {
                        if (!field.settingSuggestion) {
                            field.templateId = null;
                        }
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s
                    ) {}
                }
        );

        responseInput.setOnItemClickListener(
                (parent, view, position, id) -> {

                    String selectedName =
                            (String) parent.getItemAtPosition(position);

                    MovementTemplate selected =
                            findTemplate(selectedName);

                    if (selected != null) {
                        field.templateId = selected.getTemplateId();
                    }
                }
        );

        return field;
    }

    private void loadResponses(MovementTemplate source) {
        for (ResponseField field : responseFields.values()) {
            loadSuggestionsForField(source, field);
        }
    }

    private void loadSuggestionsForField(MovementTemplate source, ResponseField field) {

        listener.onLoadResponses(source, suggestions -> {

            if (dialog == null || !dialog.isShowing()) return;

            ResponseField current =
                    responseFields.get(
                            field.defender.getCombatantId()
                    );

            if (current != field) return;

            List<String> names = new ArrayList<>();

            for (MovementTemplate suggestion : suggestions) {
                names.add(suggestion.getName());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    context,
                    android.R.layout.simple_dropdown_item_1line,
                    names
            );

            field.input.setAdapter(adapter);

            if (!editingExistingAction && field.input.getText().toString().trim().isEmpty() && !suggestions.isEmpty()) {
                MovementTemplate first = suggestions.get(0);

                field.settingSuggestion = true;

                field.input.setText(first.getName(), false);
                field.templateId = first.getTemplateId();

                field.settingSuggestion = false;
            }
        });
    }

    private void populateExistingAction() {
        ChoreoAction attack = null;

        for (ChoreoAction action : existingActions) {
            if ("Attack".equalsIgnoreCase(action.getActionType())) {
                attack = action;
                break;
            }
        }

        if (attack == null) {
            Toast.makeText(context, "Unable to find the original attack action.", Toast.LENGTH_LONG).show();
            dialog.dismiss();
            return;
        }

        for (int i = 0; i < combatants.size(); i++) {
            if (combatants.get(i).getCombatantId() == attack.getCombatantId()) {
                aggressorSpinner.setSelection(i);
                break;
            }
        }

        aggressorActionInput.setText(attack.getName());
        aggressorNotesInput.setText(attack.getNotes() == null ? "" : attack.getNotes());

        updatingTargets = true;

        for (ChoreoAction action : existingActions) {
            if ("Defense".equalsIgnoreCase(action.getActionType())) {
                CheckBox checkBox = targetCheckBoxes.get(action.getCombatantId());

                if (checkBox != null) {
                    checkBox.setChecked(true);
                }
            }
        }

        updatingTargets = false;
        rebuildResponses();

        for (ChoreoAction action : existingActions) {
            if (!"Defense".equalsIgnoreCase(action.getActionType())) {
                continue;
            }

            ResponseField field = responseFields.get(action.getCombatantId());

            if (field == null) {
                continue;
            }

            field.input.setText(action.getName());
            field.notes.setText(action.getNotes() == null ? "" : action.getNotes());
            field.templateId = action.getTemplateId();
        }
    }

    private void submitAction(boolean nextAction) {
        if (saving) return;

        int aggressorPosition = aggressorSpinner.getSelectedItemPosition();

        if (aggressorPosition < 0 ||
                aggressorPosition >= combatants.size()) {
            Toast.makeText(
                    context,
                    "Select an aggressor.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String actionName =
                aggressorActionInput.getText().toString().trim();

        if (actionName.isEmpty()) {
            aggressorActionInput.setError("Enter an action.");
            return;
        }

        List<Combatant> targets = getSelectedTargets();

        if (targets.isEmpty()) {
            Toast.makeText(
                    context,
                    "Select at least one defender.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Combatant aggressor = combatants.get(aggressorPosition);

        ActionEntryData data = new ActionEntryData();

        data.aggressor = aggressor;
        data.actionName = actionName;
        data.aggressorNotes = aggressorNotesInput.getText().toString().trim();

        for (Combatant defender : targets) {
            ResponseField field = responseFields.get(defender.getCombatantId());

            if (field == null) continue;

            String response = field.input.getText().toString().trim();
            String notes = field.notes.getText().toString().trim();

            if (response.isEmpty()) {
                continue;
            }

            data.responses.add(
                    new ActionEntryData.DefenderResponse(
                            defender,
                            response,
                            notes,
                            field.templateId
                    )
            );
        }

        saving = true;
        setButtonsEnabled(false);

        ActionEntryDialog.SaveCallback callback = (success, errorMessage) ->
                mainHandler.post(() -> {
                    saving = false;

                    if (dialog == null || !dialog.isShowing()) {
                        return;
                    }

                    if (!success) {
                        setButtonsEnabled(true);

                        Toast.makeText(
                                context,
                                errorMessage == null ? "Unable to save action." : errorMessage,
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (nextAction && !editingExistingAction) {
                        clearForNextAction();
                        setButtonsEnabled(true);
                    } else {
                        dialog.dismiss();
                    }
                });

        if (editingExistingAction) {
            listener.onUpdateAction(data, existingRow, existingActions, callback);

        } else {
            listener.onSaveAction(data, nextAction, callback);
        }
    }

    private void clearForNextAction() {
        aggressorActionInput.setText("");
        aggressorNotesInput.setText("");

        for (ResponseField field : responseFields.values()) {
            field.input.setText("");
            field.notes.setText("");
            field.templateId = null;
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        if (saveButton != null) saveButton.setEnabled(enabled);
        if (nextButton != null) nextButton.setEnabled(enabled);
    }

    private List<Combatant> getSelectedTargets() {
        List<Combatant> selected = new ArrayList<>();

        for (Combatant combatant : combatants) {

            CheckBox checkBox =
                    targetCheckBoxes.get(combatant.getCombatantId());

            if (checkBox != null && checkBox.isChecked()
                    && !isCurrentAggressor(combatant)) {
                selected.add(combatant);
            }
        }

        return selected;
    }

    private boolean isCurrentAggressor(Combatant combatant) {

        if (aggressorSpinner == null) return false;

        int position = aggressorSpinner.getSelectedItemPosition();

        return position >= 0 &&
                position < combatants.size() &&
                combatants.get(position).getCombatantId()
                        == combatant.getCombatantId();
    }

    private Combatant findCombatant(int id) {

        for (Combatant combatant : combatants) {
            if (combatant.getCombatantId() == id) {
                return combatant;
            }
        }

        return null;
    }

    private MovementTemplate findTemplate(String name) {

        if (name == null) return null;

        for (MovementTemplate template : templates) {
            if (template.getName().equalsIgnoreCase(name.trim())) {
                return template;
            }
        }

        return null;
    }

    private LinearLayout createPanel() {

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(12), dp(12), dp(12));
        panel.setBackground(cardBackground());

        return panel;
    }

    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.setBackground(cardBackground());

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(6), 0, dp(6));
        card.setLayoutParams(params);

        return card;
    }

    private void addHeading(LinearLayout parent, String text) {

        TextView heading = new TextView(context);
        heading.setText(text);
        heading.setTextSize(13);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setTextColor(color(R.color.choreo_purple));
        heading.setPadding(0, 0, 0, dp(10));

        parent.addView(heading);
    }

    private void addLabel(LinearLayout parent, String text) {

        TextView label = new TextView(context);
        label.setText(text);
        label.setTextSize(12);
        label.setTextColor(color(R.color.choreo_muted));
        label.setPadding(0, dp(10), 0, dp(4));

        parent.addView(label);
    }

    private void addDivider(LinearLayout parent) {

        View divider = new View(context);
        divider.setBackgroundColor(color(R.color.choreo_border));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        params.setMargins(0, dp(12), 0, dp(12));

        parent.addView(divider, params);
    }

    private CheckBox createTargetCheckBox(String text) {

        CheckBox checkBox = new CheckBox(context);
        checkBox.setText(text);
        checkBox.setTextSize(13);
        checkBox.setTextColor(color(R.color.choreo_text));
        checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(
                        color(R.color.choreo_purple)
                )
        );

        return checkBox;
    }

    private AutoCompleteTextView createAutoCompleteInput(String hint) {

        AutoCompleteTextView input =
                new AutoCompleteTextView(context);

        input.setHint(hint);
        input.setTextSize(14);
        input.setSingleLine(true);
        input.setPadding(dp(10), dp(8), dp(10), dp(8));
        input.setTextColor(color(R.color.choreo_text));
        input.setHintTextColor(color(R.color.choreo_muted));
        input.setBackground(inputBackground());

        configureKeyboardDone(input);

        return input;
    }

    private EditText createNotesInput(String hint) {

        EditText input = new EditText(context);

        input.setHint(hint);
        input.setTextSize(13);
        input.setMinLines(2);
        input.setMaxLines(4);
        input.setGravity(Gravity.TOP);
        input.setPadding(dp(10), dp(8), dp(10), dp(8));
        input.setTextColor(color(R.color.choreo_text));
        input.setHintTextColor(color(R.color.choreo_muted));
        input.setBackground(inputBackground());

        configureKeyboardDone(input);

        return input;
    }

    private GradientDrawable cardBackground() {

        GradientDrawable background = new GradientDrawable();
        background.setColor(color(R.color.choreo_card));
        background.setCornerRadius(dp(12));
        background.setStroke(
                dp(1),
                color(R.color.choreo_border)
        );

        return background;
    }

    private GradientDrawable inputBackground() {

        GradientDrawable background = new GradientDrawable();
        background.setColor(color(R.color.choreo_background));
        background.setCornerRadius(dp(8));
        background.setStroke(
                dp(1),
                color(R.color.choreo_border)
        );

        return background;
    }

    private int color(int resourceId) {
        return ContextCompat.getColor(context, resourceId);
    }

    private int dp(float value) {
        return (int) (value * context.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private static class ResponseField {

        final Combatant defender;
        final LinearLayout card;
        final AutoCompleteTextView input;
        final EditText notes;

        Integer templateId;
        boolean settingSuggestion = false;

        ResponseField(
                Combatant defender,
                LinearLayout card,
                AutoCompleteTextView input,
                EditText notes
        ) {
            this.defender = defender;
            this.card = card;
            this.input = input;
            this.notes = notes;
        }
    }

    private void selectOtherCombatantAsDefender(int aggressorPosition) {
        if (combatants.size() != 2) {
            return;
        }

        updatingTargets = true;

        for (int i = 0; i < combatants.size(); i++) {
            Combatant combatant = combatants.get(i);
            CheckBox checkBox = targetCheckBoxes.get(combatant.getCombatantId());

            if (checkBox != null) {
                checkBox.setChecked(i != aggressorPosition);
            }
        }

        if (allTargetsCheckBox != null) {
            allTargetsCheckBox.setChecked(false);
        }

        updatingTargets = false;
        rebuildResponses();
    }

    private Button createDialogButton(String text, int textColor, int backgroundColor, int borderColor) {
        Button button = new Button(context);

        button.setText(text);
        button.setTextSize(12);
        button.setTextColor(color(textColor));
        button.setTypeface(null, android.graphics.Typeface.BOLD);
        button.setAllCaps(false);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setPadding(dp(8), 0, dp(8), 0);
        button.setBackground(createButtonBackground(backgroundColor, borderColor));

        return button;
    }

    private GradientDrawable createButtonBackground(int backgroundColor, int borderColor) {
        GradientDrawable background = new GradientDrawable();

        background.setColor(color(backgroundColor));
        background.setCornerRadius(dp(10));
        background.setStroke(dp(1), color(borderColor));

        return background;
    }

    private void configureKeyboardDone(EditText input) {
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);

        input.setOnEditorActionListener((view, actionId, event) -> {
            boolean enterPressed =
                    event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN;

            if (actionId == EditorInfo.IME_ACTION_DONE || enterPressed) {
                hideKeyboard(view);
                return true;
            }

            return false;
        });

        input.setOnKeyListener((view, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN) {
                hideKeyboard(view);
                return true;
            }

            return false;
        });

        input.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                view.post(() -> {
                    Rect rectangle = new Rect();
                    view.getDrawingRect(rectangle);
                    view.requestRectangleOnScreen(rectangle, true);
                });
            }
        });
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);

        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }

        view.clearFocus();
    }

    private static class ResponseSnapshot {

        final String response;
        final String notes;
        final Integer templateId;

        ResponseSnapshot(
                String response,
                String notes,
                Integer templateId
        ) {
            this.response = response;
            this.notes = notes;
            this.templateId = templateId;
        }
    }
}