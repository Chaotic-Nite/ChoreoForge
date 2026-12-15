package com.example.choreoforge.scene;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoAction;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.ChoreoRow;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;
import com.example.choreoforge.database.movement.MovementConnection;
import com.example.choreoforge.database.movement.MovementTemplate;
import com.example.choreoforge.ui.WindowInsetsHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChoreographyEditorActivity extends AppCompatActivity {

    private ChoreoForgeDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int sceneId;
    private int currentSequenceId = -1;

    private TextView sceneTitle;
    private LinearLayout tableContainer;

    private Button addCountButton;
    private Button breakSequenceButton;
    private ImageButton fitTableButton;
    private FrameLayout tableScaleFrame;
    private HorizontalScrollView tableHorizontalScroll;
    private ScrollView tableVerticalScroll;

    private float tableScale = 1f;
    private boolean tableFitApplied = false;

    private ImageButton editModeButton;
    private LinearLayout editorControls;

    private boolean editingMode = false;

    private List<Combatant> combatants = new ArrayList<>();
    private List<Sequence> sequences = new ArrayList<>();

    private static final int COUNT_COLUMN_WIDTH = 65;
    private static final int COMBATANT_COLUMN_WIDTH = 220;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choreography_editor);

        WindowInsetsHelper.apply(findViewById(R.id.choreographyEditorRoot), getWindow());

        database = DatabaseProvider.getDatabase(this);

        sceneId = getIntent().getIntExtra("sceneId", -1);

        sceneTitle = findViewById(R.id.editorSceneTitle);
        tableContainer = findViewById(R.id.choreographyTable);

        addCountButton = findViewById(R.id.btnAddCount);
        breakSequenceButton = findViewById(R.id.btnBreakSequence);

        fitTableButton = findViewById(R.id.btnFitTable);

        tableHorizontalScroll = findViewById(R.id.tableHorizontalScroll);
        tableVerticalScroll = findViewById(R.id.tableVerticalScroll);
        tableScaleFrame = findViewById(R.id.tableScaleFrame);

        fitTableButton.setOnClickListener(v -> toggleTableFit());

        editModeButton = findViewById(R.id.btnEditMode);
        editorControls = findViewById(R.id.editorControls);

        editorControls.setVisibility(View.GONE);

        editModeButton.setOnClickListener(view -> toggleEditingMode());

        ImageButton backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(view -> finish());

        addCountButton.setText("Add Action");
        addCountButton.setOnClickListener(view -> openAddActionDialog());

        breakSequenceButton.setOnClickListener(view -> breakSequence());

        if (sceneId == -1) {
            finish();
            return;
        }

        loadEditor();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void loadEditor() {

        executor.execute(() -> {
            Scene scene = database.sceneDao().getSceneById(sceneId);

            if (scene == null) {
                runOnUiThread(this::finish);
                return;
            }

            List<Combatant> existingCombatants = database.combatantDao().getCombatantsForScene(sceneId);

            database.runInTransaction(() -> {

                Set<String> existingLetters = new HashSet<>();

                for (Combatant combatant : existingCombatants) {
                    existingLetters.add(combatant.getLetter());
                }

                for (int i = 0; i < scene.getNumberOfFighters(); i++) {
                    String letter = getCombatantLetter(i);

                    if (!existingLetters.contains(letter)) {

                        Combatant combatant = new Combatant(
                                sceneId,
                                letter,
                                "Combatant " + letter,
                                scene.getWeaponClassification(),
                                i
                        );

                        database.combatantDao().insert(combatant);
                    }
                }
            });

            List<Combatant> loadedCombatants = database.combatantDao().getCombatantsForScene(sceneId);

            List<Sequence> loadedSequences = database.sequenceDao().getSequencesForScene(sceneId);

            if (loadedSequences.isEmpty()) {
                Sequence firstSequence = new Sequence(sceneId, "Sequence 1", "", 0);

                long id = database.sequenceDao().insert(firstSequence);

                Sequence savedSequence = database.sequenceDao().getSequenceById((int) id);

                if (savedSequence != null) {
                    loadedSequences.add(savedSequence);
                }
            }

            if (loadedSequences.isEmpty()) {
                runOnUiThread(this::finish);
                return;
            }

            int loadedCurrentSequenceId = loadedSequences.get(loadedSequences.size() - 1).getSequenceId();

            Map<Integer, List<ChoreoRow>> rowsBySequence = new HashMap<>();
            Map<Integer, List<ChoreoAction>> actionsByRow = new HashMap<>();

            for (Sequence sequence : loadedSequences) {
                List<ChoreoRow> rows = database.choreoRowDao().getRowsForSequence(sequence.getSequenceId());

                rowsBySequence.put(sequence.getSequenceId(), rows);

                for (ChoreoRow row : rows) {
                    List<ChoreoAction> actions = database.choreoActionDao().getActionsForRow(row.getRowId());

                    actionsByRow.put(row.getRowId(), actions);
                }
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                combatants = loadedCombatants;
                sequences = loadedSequences;

                currentSequenceId = loadedCurrentSequenceId;

                sceneTitle.setText(scene.getName());

                buildChoreographyTable(rowsBySequence, actionsByRow);
            });
        });
    }

    private void buildChoreographyTable(Map<Integer, List<ChoreoRow>> rowsBySequence,
                                        Map<Integer, List<ChoreoAction>> actionsByRow) {

        boolean wasFitted = tableFitApplied;
        float previousScale = tableScale;

        if (wasFitted) {
            ViewGroup.LayoutParams tableParams = tableContainer.getLayoutParams();
            tableParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            tableParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            tableContainer.setLayoutParams(tableParams);

            ViewGroup.LayoutParams frameParams = tableScaleFrame.getLayoutParams();
            frameParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            frameParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            tableScaleFrame.setLayoutParams(frameParams);

            ViewGroup.LayoutParams scrollParams = tableVerticalScroll.getLayoutParams();
            scrollParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            tableVerticalScroll.setLayoutParams(scrollParams);
        }

        tableContainer.removeAllViews();

        if (combatants.isEmpty()) {

            TextView message = new TextView(this);

            message.setText(
                    "No combatants have been assigned to this scene. " +
                            "Return to Manage Combatants to add them."
            );

            message.setTextSize(16);
            message.setPadding(dp(12), dp(20), dp(12), dp(20));

            tableContainer.addView(message);

            addCountButton.setEnabled(false);
            breakSequenceButton.setEnabled(false);

            return;
        }

        addCountButton.setEnabled(true);
        breakSequenceButton.setEnabled(true);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);

        header.addView(createCell("", COUNT_COLUMN_WIDTH, true));

        for (Combatant combatant : combatants) {

            String weapon = combatant.getWeaponClassification();

            if (weapon == null || weapon.trim().isEmpty()) {
                weapon = "Unspecified";
            }

            String name = combatant.getName();

            if (name == null || name.trim().isEmpty()) {
                name = "Combatant";
            }

            String heading = combatant.getLetter() + " - " + name + "\n(" + weapon + ")";

            header.addView(createCell(heading, COMBATANT_COLUMN_WIDTH, true));
        }

        tableContainer.addView(header);

        for (Sequence sequence : sequences) {

            tableContainer.addView(createSequenceHeading(sequence));

            List<ChoreoRow> rows = rowsBySequence.get(sequence.getSequenceId());

            if (rows == null) {
                continue;
            }

            for (ChoreoRow row : rows) {

                List<ChoreoAction> actions = actionsByRow.get(row.getRowId());

                addDisplayedRow(row, actions);
            }
        }

        if (wasFitted) {
            tableContainer.post(() -> {
                applyTableScale(previousScale);
            });
        }

        updateFitButtonVisibility();
    }

    private View createSequenceHeading(Sequence sequence) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setPadding(dp(14), dp(10), dp(8), dp(10));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(239, 232, 248));
        background.setCornerRadius(dp(10));
        background.setStroke(dp(1), Color.rgb(204, 187, 224));
        container.setBackground(background);

        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setOrientation(LinearLayout.VERTICAL);

        String name = sequence.getName();
        if (name == null || name.trim().isEmpty()) {
            name = "Sequence";
        }

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(65, 38, 99));

        textContainer.addView(title);

        String description = sequence.getDescription();

        if (description != null && !description.trim().isEmpty()) {
            TextView subtitle = new TextView(this);
            subtitle.setText(description);
            subtitle.setTextSize(12);
            subtitle.setTextColor(Color.rgb(100, 90, 110));
            subtitle.setPadding(0, dp(3), 0, 0);

            textContainer.addView(subtitle);
        }

        container.addView(
                textContainer,
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1)
        );

        if (editingMode) {
            Button addActionButton = new Button(this);
            addActionButton.setText("+ Action");
            addActionButton.setTextSize(12);
            addActionButton.setAllCaps(false);
            addActionButton.setTextColor(Color.rgb(91, 55, 135));

            addActionButton.setOnClickListener(v -> {
                currentSequenceId = sequence.getSequenceId();
                openAddActionDialog();
            });

            container.addView(
                    addActionButton,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42))
            );

            Button editButton = new Button(this);
            editButton.setText("Edit");
            editButton.setTextSize(12);
            editButton.setAllCaps(false);
            editButton.setTextColor(Color.rgb(91, 55, 135));
            editButton.setOnClickListener(v -> editSequence(sequence));

            container.addView(
                    editButton,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42))
            );

            Button deleteSequenceButton = new Button(this);
            deleteSequenceButton.setText("Delete");
            deleteSequenceButton.setTextSize(12);
            deleteSequenceButton.setAllCaps(false);
            deleteSequenceButton.setTextColor(Color.rgb(170, 55, 65));

            deleteSequenceButton.setOnClickListener(v -> confirmDeleteSequence(sequence));

            container.addView(
                    deleteSequenceButton,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42))
            );
        }

        int totalWidth = COUNT_COLUMN_WIDTH
                + (COMBATANT_COLUMN_WIDTH * combatants.size());

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(totalWidth),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(24), 0, dp(10));
        container.setLayoutParams(params);

        return container;
    }
    private void addDisplayedRow(ChoreoRow row, List<ChoreoAction> actions) {
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setGravity(Gravity.TOP);

        LinearLayout countCell = new LinearLayout(this);
        countCell.setOrientation(LinearLayout.VERTICAL);
        countCell.setGravity(Gravity.CENTER);
        countCell.setPadding(dp(3), dp(6), dp(3), dp(6));

        GradientDrawable countBackground = new GradientDrawable();
        countBackground.setColor(Color.rgb(250, 249, 252));
        countBackground.setCornerRadius(dp(3));
        countBackground.setStroke(dp(1), Color.rgb(229, 225, 234));

        countCell.setBackground(countBackground);

        TextView countLabel = new TextView(this);
        countLabel.setText(row.getCountLabel());
        countLabel.setGravity(Gravity.CENTER);
        countLabel.setTextColor(Color.rgb(125, 117, 134));
        countLabel.setTypeface(null, Typeface.BOLD);
        countLabel.setTextSize(13);

        countCell.addView(countLabel);

        if (editingMode) {
            ImageButton deleteButton = new ImageButton(this);
            deleteButton.setImageResource(android.R.drawable.ic_menu_delete);
            deleteButton.setContentDescription("Delete entire count");

            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(dp(30), dp(30));
            buttonParams.setMargins(0, dp(4), 0, 0);

            countCell.addView(deleteButton, buttonParams);

            deleteButton.setOnClickListener(v -> confirmDeleteRow(row));
        }

        rowLayout.addView(
                countCell,
                new LinearLayout.LayoutParams(dp(COUNT_COLUMN_WIDTH), ViewGroup.LayoutParams.MATCH_PARENT)
        );

        for (Combatant combatant : combatants) {
            LinearLayout actionCell = createActionCell(combatant, actions);
            rowLayout.addView(actionCell);
        }

        tableContainer.addView(rowLayout);
    }

    private TextView createCell(String text, int width, boolean header) {
        TextView cell = new TextView(this);

        cell.setText(text);
        cell.setTextSize(13);
        cell.setGravity(Gravity.CENTER_VERTICAL);
        cell.setPadding(dp(10), dp(12), dp(10), dp(12));
        cell.setMinHeight(dp(52));

        if (header) {
            cell.setTypeface(null, Typeface.BOLD);
            cell.setTextColor(Color.rgb(65, 38, 99));
        } else {
            cell.setTextColor(Color.rgb(125, 117, 134));
        }

        GradientDrawable background = new GradientDrawable();

        background.setColor(
                header ? Color.rgb(239, 232, 248) : Color.rgb(250, 249, 252)
        );

        background.setCornerRadius(dp(3));
        background.setStroke(dp(1), Color.rgb(229, 225, 234));
        cell.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(width), ViewGroup.LayoutParams.MATCH_PARENT);

        cell.setLayoutParams(params);

        return cell;
    }

    private LinearLayout createActionCell(Combatant combatant, List<ChoreoAction> actions) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_VERTICAL);

        cell.setPadding(dp(10), dp(9), dp(10), dp(9));

        cell.setMinimumHeight(dp(58));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(3));
        background.setStroke(dp(1), Color.rgb(229, 225, 234));

        cell.setBackground(background);

        LinearLayout.LayoutParams cellParams =
                new LinearLayout.LayoutParams(dp(COMBATANT_COLUMN_WIDTH), ViewGroup.LayoutParams.MATCH_PARENT);

        cell.setLayoutParams(cellParams);

        List<ChoreoAction> attacks = new ArrayList<>();
        List<ChoreoAction> defenses = new ArrayList<>();

        if (actions != null) {
            for (ChoreoAction action : actions) {
                if (action.getCombatantId() != combatant.getCombatantId()) {
                    continue;
                }

                String type = action.getActionType();

                if ("Defense".equalsIgnoreCase(type)) {
                    defenses.add(action);
                } else {
                    attacks.add(action);
                }
            }
        }

        for (ChoreoAction action : attacks) {
            addActionContent(cell, action, true);
        }

        for (ChoreoAction action : defenses) {
            addActionContent(cell, action, false);
        }

        return cell;
    }

    private void addActionContent(LinearLayout cell, ChoreoAction action, boolean isAttack) {
        LinearLayout actionContainer = new LinearLayout(this);
        actionContainer.setOrientation(LinearLayout.VERTICAL);

        actionContainer.setPadding(dp(7), dp(5), dp(7), dp(5));

        GradientDrawable actionBackground = new GradientDrawable();

        if (isAttack) {
            actionBackground.setColor(Color.rgb(246, 241, 251));
            actionBackground.setCornerRadius(dp(6));
        } else {
            actionBackground.setColor(Color.rgb(249, 248, 251));
            actionBackground.setCornerRadius(dp(6));
        }

        actionContainer.setBackground(actionBackground);

        if (editingMode) {

            LinearLayout actionControls = new LinearLayout(this);
            actionControls.setOrientation(LinearLayout.HORIZONTAL);
            actionControls.setGravity(Gravity.END);

            ImageButton editButton = new ImageButton(this);
            editButton.setImageResource(android.R.drawable.ic_menu_edit);
            editButton.setContentDescription("Edit action");

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(dp(32), dp(32));

            buttonParams.setMargins(dp(3), 0, dp(3), 0);

            actionControls.addView(editButton, buttonParams);
           actionContainer.addView(actionControls);

            editButton.setOnClickListener(v -> editAction(action));
        }

        LinearLayout.LayoutParams actionParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        actionParams.setMargins(0, dp(2), 0, dp(4));
        actionContainer.setLayoutParams(actionParams);

        TextView typeLabel = new TextView(this);

        typeLabel.setText(isAttack ? "ATTACK" : "DEFENSE");
        typeLabel.setTextSize(9);
        typeLabel.setTypeface(null, Typeface.BOLD);

        typeLabel.setTextColor(
                isAttack ? Color.rgb(91, 55, 135) : Color.rgb(125, 117, 134)
        );

        actionContainer.addView(typeLabel);

        TextView actionName = new TextView(this);

        actionName.setText(action.getName());
        actionName.setTextSize(14);
        actionName.setTypeface(null, Typeface.BOLD);
        actionName.setTextColor(Color.rgb(48, 43, 54));
        actionName.setPadding(0, dp(2), 0, 0);
        actionContainer.addView(actionName);

        String notes = action.getNotes();

        if (notes != null && !notes.trim().isEmpty()) {
            TextView notesView = new TextView(this);

            notesView.setText(notes);
            notesView.setTextSize(11);
            notesView.setTextColor(Color.rgb(125, 117, 134));

            notesView.setPadding(0, dp(4), 0, 0);

            actionContainer.addView(notesView);
        }

        cell.addView(actionContainer);
    }

    private void openAddActionDialog() {
        if (combatants == null || combatants.isEmpty()) {
            Toast.makeText(
                    this,
                    "No combatants are available for this scene.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        addCountButton.setEnabled(false);

        executor.execute(() -> {
            try {
                List<MovementTemplate> templates = database.movementTemplateDao().getAllTemplates();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        addCountButton.setEnabled(true);
                        return;
                    }

                    ActionEntryDialog dialog = new ActionEntryDialog(
                            this, combatants, templates, new ActionEntryDialog.Listener() {

                                @Override
                                public void onLoadResponses(MovementTemplate source,
                                                            ActionEntryDialog.ResponseCallback callback) {

                                    loadResponseSuggestions(source, callback);
                                }

                                @Override
                                public void onSaveAction(ActionEntryData data, boolean nextAction,
                                                         ActionEntryDialog.SaveCallback callback) {

                                    saveActionFromDialog(data, nextAction, callback);
                                }

                                @Override
                                public void onUpdateAction(ActionEntryData data, ChoreoRow row,
                                                           List<ChoreoAction> existingActions,
                                                           ActionEntryDialog.SaveCallback callback) {

                                    updateActionFromDialog(data, row, existingActions, callback);
                                }

                                @Override
                                public void onDismiss() {
                                    addCountButton.setEnabled(true);
                                }
                            }
                    );

                    dialog.show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    addCountButton.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Unable to load movement library: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }
    private void loadResponseSuggestions(MovementTemplate source, ActionEntryDialog.ResponseCallback callback) {

        executor.execute(() -> {

            try {
                List<MovementConnection> connections =
                        database.movementConnectionDao()
                                .getConnectionsByType(source.getTemplateId(),"Response");

                List<MovementTemplate> suggestions = new ArrayList<>();

                for (MovementConnection connection : connections) {
                    MovementTemplate response = database.movementTemplateDao()
                                    .getTemplateById(connection.getResponseTemplateId());

                    if (response != null) {
                        suggestions.add(response);
                    }
                }

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {
                        callback.onLoaded(suggestions);
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {
                        callback.onLoaded(new ArrayList<>());
                    }
                });
            }
        });
    }
    private void saveActionFromDialog(ActionEntryData data, boolean nextAction, ActionEntryDialog.SaveCallback callback) {
        final int targetSequenceId = currentSequenceId;

        executor.execute(() -> {

            try {
                Integer aggressorTemplateId = null;

                MovementTemplate aggressorTemplate = findTemplateByName(data.actionName);

                if (aggressorTemplate != null) {
                    aggressorTemplateId = aggressorTemplate.getTemplateId();
                }

                Integer lastPosition = database.choreoRowDao().getLastPosition(targetSequenceId);

                int position = lastPosition == null ? 0 : lastPosition + 1;
                final Integer finalTemplateId = aggressorTemplateId;

                database.runInTransaction(() -> {
                    long rowId = database.choreoRowDao().insert(
                            new ChoreoRow(
                                    targetSequenceId,
                                    String.valueOf(position + 1),
                                    position,
                                    false
                            )
                    );

                    database.choreoActionDao().insert(
                            new ChoreoAction(
                                    (int) rowId,
                                    data.aggressor.getCombatantId(),
                                    null,
                                    false,
                                    data.actionName,
                                    finalTemplateId,
                                    "Attack",
                                    0,
                                    data.aggressorNotes
                            )
                    );

                    for (ActionEntryData.DefenderResponse response : data.responses) {
                        database.choreoActionDao().insert(
                                new ChoreoAction(
                                        (int) rowId,
                                        response.defender.getCombatantId(),
                                        data.aggressor.getCombatantId(),
                                        false,
                                        response.responseName,
                                        response.templateId,
                                        "Defense",
                                        0,
                                        response.notes
                                )
                        );
                    }
                });

                recalculateCountLabels();

                reloadTable();

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        callback.onComplete(true, null);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        callback.onComplete(
                                false,
                                "Unable to save action: " + e.getMessage()
                        );
                    }
                });
            }
        });
    }
    private MovementTemplate findTemplateByName(String name) {

        List<MovementTemplate> templates = database.movementTemplateDao().getAllTemplates();

        for (MovementTemplate template : templates) {

            if (template.getName().equalsIgnoreCase(name)) {
                return template;
            }
        }

        return null;
    }

    private void breakSequence() {
        breakSequenceButton.setEnabled(false);

        executor.execute(() -> {

            try {
                List<Sequence> existingSequences =
                        database.sequenceDao().getSequencesForScene(sceneId);

                int nextPosition = existingSequences.size();
                String nextName = "Sequence " + (nextPosition + 1);

                Sequence newSequence = new Sequence(sceneId, nextName, "", nextPosition);

                long newId = database.sequenceDao().insert(newSequence);

                Sequence savedSequence =
                        database.sequenceDao().getSequenceById((int) newId);

                if (savedSequence == null) {
                    runOnUiThread(() -> {
                        breakSequenceButton.setEnabled(true);
                        Toast.makeText(
                                this,
                                "Unable to create the next sequence.",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                    return;
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    currentSequenceId = savedSequence.getSequenceId();

                    reloadTable();
                });

            } catch (Exception e) {
                Log.e("ChoreoForge", "Error creating sequence", e);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    breakSequenceButton.setEnabled(true);

                    Toast.makeText(this,"Could not create the next sequence.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void reloadTable() {
        executor.execute(() -> {
            try {
                List<Sequence> loadedSequences =
                        database.sequenceDao().getSequencesForScene(sceneId);

                Map<Integer, List<ChoreoRow>> rowsBySequence = new HashMap<>();

                Map<Integer, List<ChoreoAction>> actionsByRow = new HashMap<>();

                for (Sequence sequence : loadedSequences) {
                    List<ChoreoRow> rows =
                            database.choreoRowDao().getRowsForSequence(sequence.getSequenceId());

                    rowsBySequence.put(sequence.getSequenceId(), rows);

                    for (ChoreoRow row : rows) {
                        actionsByRow.put(
                                row.getRowId(),
                                database.choreoActionDao().getActionsForRow(row.getRowId())
                        );
                    }
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    sequences = loadedSequences;

                    addCountButton.setEnabled(true);
                    breakSequenceButton.setEnabled(true);

                    buildChoreographyTable(rowsBySequence, actionsByRow);
                });

            } catch (Exception e) {
               Log.e("ChoreoForge", "Error reloading choreography table", e);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    addCountButton.setEnabled(true);
                    breakSequenceButton.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Unable to refresh the choreography.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void editSequence(Sequence sequence) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText nameInput = new EditText(this);
        nameInput.setHint("Sequence name");
        nameInput.setSingleLine(true);
        nameInput.setText(sequence.getName());

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Description or notes");
        descriptionInput.setMinLines(2);
        descriptionInput.setGravity(Gravity.TOP);
        descriptionInput.setText(sequence.getDescription());

        CheckBox continueCountCheck = new CheckBox(this);
        continueCountCheck.setText("Continue count from previous sequence");
        continueCountCheck.setTextColor(Color.rgb(48, 43, 54));
        continueCountCheck.setTextSize(14);
        continueCountCheck.setButtonTintList(ColorStateList.valueOf(Color.rgb(91, 55, 135)));

        continueCountCheck.setChecked(sequence.isContinueCountFromPrevious());

        LinearLayout.LayoutParams checkParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        checkParams.setMargins(0, dp(12), 0, dp(4));

        form.addView(nameInput);
        form.addView(descriptionInput);
        form.addView(continueCountCheck, checkParams);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Sequence")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String name = nameInput.getText().toString().trim();
                        String description = descriptionInput.getText().toString().trim();

                        if (name.isEmpty()) {
                            nameInput.setError("Enter a sequence name");
                            return;
                        }

                        sequence.setName(name);
                        sequence.setDescription(description);
                        sequence.setContinueCountFromPrevious(continueCountCheck.isChecked());

                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);

                        executor.execute(() -> {
                            try {
                                database.runInTransaction(() -> {
                                    database.sequenceDao().update(sequence);
                                    recalculateCountLabels();
                                });

                                runOnUiThread(() -> {
                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    dialog.dismiss();
                                    reloadTable();
                                });

                            } catch (Exception e) {
                                Log.e("ChoreoForge", "Error updating sequence", e);

                                runOnUiThread(() -> {
                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);

                                    Toast.makeText(
                                            this,
                                            "Unable to update sequence: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });
                            }
                        });
                    });
        });

        dialog.show();
    }

    private void toggleEditingMode() {
        editingMode = !editingMode;

        if (editingMode) {
            editorControls.setVisibility(View.VISIBLE);
            editModeButton.setImageResource(android.R.drawable.ic_menu_view);
            editModeButton.setContentDescription("Finish editing");
        } else {
            editorControls.setVisibility(View.GONE);
            editModeButton.setImageResource(android.R.drawable.ic_menu_edit);
            editModeButton.setContentDescription("Edit choreography");
        }

        executor.execute(this::reloadTable);
    }

    private String getCombatantLetter(int position) {
        StringBuilder result = new StringBuilder();
        int number = position + 1;

        while (number > 0) {
            number--;
            result.insert(0, (char) ('A' + (number % 26)));
            number /= 26;
        }

        return result.toString();
    }

    private void editAction(ChoreoAction action) {
        addCountButton.setEnabled(false);

        executor.execute(() -> {
            try {
                ChoreoRow row = database.choreoRowDao()
                        .getRowById(action.getRowId());

                if (row == null) {
                    runOnUiThread(() -> {
                        addCountButton.setEnabled(true);

                        Toast.makeText(
                                this,
                                "Unable to find the choreography count.",
                                Toast.LENGTH_LONG
                        ).show();
                    });

                    return;
                }

                List<ChoreoAction> existingActions = database.choreoActionDao().getActionsForRow(row.getRowId());

                List<MovementTemplate> templates = database.movementTemplateDao().getAllTemplates();

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        addCountButton.setEnabled(true);
                        return;
                    }

                    ActionEntryDialog dialog = new ActionEntryDialog(this, combatants, templates,
                            new ActionEntryDialog.Listener() {

                                @Override
                                public void onLoadResponses(MovementTemplate source,
                                                            ActionEntryDialog.ResponseCallback callback) {
                                    loadResponseSuggestions(source, callback);
                                }

                                @Override
                                public void onSaveAction(ActionEntryData data, boolean nextAction,
                                                         ActionEntryDialog.SaveCallback callback) {
                                    saveActionFromDialog(data, nextAction, callback);
                                }

                                @Override
                                public void onUpdateAction(ActionEntryData data, ChoreoRow existingRow,
                                                           List<ChoreoAction> actions,
                                                           ActionEntryDialog.SaveCallback callback) {
                                    updateActionFromDialog(data, existingRow, actions, callback );
                                }

                                @Override
                                public void onDismiss() {
                                    addCountButton.setEnabled(true);
                                }
                            },

                            row,
                            existingActions
                    );

                    dialog.show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    addCountButton.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Unable to open action editor: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void updateActionFromDialog(ActionEntryData data, ChoreoRow row,
                                        List<ChoreoAction> existingActions, ActionEntryDialog.SaveCallback callback) {
        executor.execute(() -> {
            try {
                MovementTemplate matchingTemplate = findTemplateByName(data.actionName);

                Integer aggressorTemplateId = matchingTemplate == null ? null : matchingTemplate.getTemplateId();

                database.runInTransaction(() -> {
                    ChoreoAction attack = null;

                    Map<Integer, ChoreoAction> existingDefenses = new HashMap<>();

                    for (ChoreoAction existingAction : existingActions) {

                        if ("Attack".equalsIgnoreCase(existingAction.getActionType())) {
                            attack = existingAction;

                        } else if ("Defense".equalsIgnoreCase(
                                existingAction.getActionType())) {

                            existingDefenses.put(existingAction.getCombatantId(), existingAction);
                        }
                    }

                    if (attack == null) {
                        throw new IllegalStateException("The original attack could not be found.");
                    }

                    attack.setCombatantId(data.aggressor.getCombatantId());
                    attack.setName(data.actionName);
                    attack.setNotes(data.aggressorNotes);
                    attack.setTemplateId(aggressorTemplateId);

                    database.choreoActionDao().update(attack);

                    Set<Integer> updatedDefenders = new HashSet<>();

                    for (ActionEntryData.DefenderResponse response : data.responses) {

                        int defenderId = response.defender.getCombatantId();

                        updatedDefenders.add(defenderId);
                        ChoreoAction existingDefense = existingDefenses.get(defenderId);

                        if (existingDefense != null) {
                            existingDefense.setCombatantId(defenderId);
                            existingDefense.setTargetCombatantId(data.aggressor.getCombatantId());
                            existingDefense.setName(response.responseName);
                            existingDefense.setNotes(response.notes);
                            existingDefense.setTemplateId(response.templateId);

                            database.choreoActionDao().update(existingDefense);

                        } else {
                            ChoreoAction newDefense = new ChoreoAction(
                                    row.getRowId(), defenderId, data.aggressor.getCombatantId(),
                                    false, response.responseName, response.templateId,
                                    "Defense", 0, response.notes
                            );

                            database.choreoActionDao().insert(newDefense);
                        }
                    }

                    for (Map.Entry<Integer, ChoreoAction> entry : existingDefenses.entrySet()) {
                        if (!updatedDefenders.contains(entry.getKey())) {
                            database.choreoActionDao().delete(entry.getValue());
                        }
                    }
                });

                reloadTable();

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {
                        callback.onComplete(true, null);

                        Toast.makeText(
                                this,
                                "Choreography action updated.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        callback.onComplete(false,"Unable to update action: " + e.getMessage());
                    }
                });
            }
        });
    }

    private void recalculateCountLabels() {
        List<Sequence> orderedSequences = database.sequenceDao().getSequencesForScene(sceneId);

        int nextCount = 1;

        for (int i = 0; i < orderedSequences.size(); i++) {
            Sequence sequence = orderedSequences.get(i);

            if (i == 0 || !sequence.isContinueCountFromPrevious()) {
                nextCount = 1;
            }

            List<ChoreoRow> rows = database.choreoRowDao().getRowsForSequence(sequence.getSequenceId());

            for (ChoreoRow row : rows) {
                row.setCountLabel(String.valueOf(nextCount));
                database.choreoRowDao().update(row);
                nextCount++;
            }
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        boolean wasFitted = tableFitApplied;

        if (wasFitted) {
            resetTableFit();
            tableContainer.post(this::fitTableToScreen);
        }
    }

    private void updateFitButtonVisibility() {
        fitTableButton.setVisibility(
                combatants.size() <= 3 && !combatants.isEmpty() ? View.VISIBLE : View.GONE
        );

        if (combatants.size() > 3 && tableFitApplied) {
            resetTableFit();
        }
    }

    private void toggleTableFit() {
        if (combatants.isEmpty() || combatants.size() > 3) {
            return;
        }

        if (tableFitApplied) {

            resetTableFit();
        } else {
            fitTableToScreen();
        }
    }

    private void fitTableToScreen() {
        tableContainer.post(() -> {
            int availableWidth = tableHorizontalScroll.getWidth()
                    - tableHorizontalScroll.getPaddingLeft()
                    - tableHorizontalScroll.getPaddingRight();

            int originalWidth = tableContainer.getWidth();
            int originalHeight = tableContainer.getHeight();

            if (availableWidth <= 0 || originalWidth <= 0 || originalHeight <= 0) {
                return;
            }

            tableScale = Math.min(1f, (float) availableWidth / originalWidth);

           FrameLayout.LayoutParams tableParams = (FrameLayout.LayoutParams) tableContainer.getLayoutParams();

            tableParams.width = originalWidth;
            tableParams.height = originalHeight;
            tableParams.gravity = Gravity.TOP | Gravity.START;

            tableContainer.setLayoutParams(tableParams);

            tableContainer.setPivotX(0);
            tableContainer.setPivotY(0);
            tableContainer.setScaleX(tableScale);
            tableContainer.setScaleY(tableScale);

            ViewGroup.LayoutParams frameParams = tableScaleFrame.getLayoutParams();

            frameParams.width = Math.round(originalWidth * tableScale);
            frameParams.height = Math.round(originalHeight * tableScale);

            tableScaleFrame.setLayoutParams(frameParams);

            ViewGroup.LayoutParams scrollParams = tableVerticalScroll.getLayoutParams();

            scrollParams.width = frameParams.width;

            tableVerticalScroll.setLayoutParams(scrollParams);

            tableFitApplied = true;

            fitTableButton.setImageResource(R.drawable.baseline_zoom_in);
            fitTableButton.setContentDescription("Reset table zoom");

            tableHorizontalScroll.scrollTo(0, 0);
            tableVerticalScroll.scrollTo(0, 0);
        });
    }

    private void resetTableFit() {
        tableContainer.setScaleX(1f);
        tableContainer.setScaleY(1f);

        ViewGroup.LayoutParams tableParams = tableContainer.getLayoutParams();
        tableParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        tableParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        tableContainer.setLayoutParams(tableParams);

        ViewGroup.LayoutParams frameParams = tableScaleFrame.getLayoutParams();
        frameParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        frameParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        tableScaleFrame.setLayoutParams(frameParams);

        ViewGroup.LayoutParams scrollParams = tableVerticalScroll.getLayoutParams();
        scrollParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        tableVerticalScroll.setLayoutParams(scrollParams);

        tableScaleFrame.requestLayout();
        tableContainer.requestLayout();
        tableVerticalScroll.requestLayout();

        tableScale = 1f;
        tableFitApplied = false;

        fitTableButton.setImageResource(R.drawable.baseline_zoom_out);
        fitTableButton.setContentDescription("Fit table to view");

        tableHorizontalScroll.scrollTo(0, 0);
        tableVerticalScroll.scrollTo(0, 0);
    }

    private void applyTableScale(float scale) {
        tableContainer.post(() -> {
            int originalWidth = tableContainer.getWidth();
            int originalHeight = tableContainer.getHeight();

            if (originalWidth <= 0 || originalHeight <= 0) {
                return;
            }

            tableScale = scale;

            ViewGroup.LayoutParams tableParams = tableContainer.getLayoutParams();

            tableParams.width = originalWidth;
            tableParams.height = originalHeight;

            tableContainer.setLayoutParams(tableParams);

            tableContainer.setPivotX(0);
            tableContainer.setPivotY(0);

            tableContainer.setScaleX(scale);
            tableContainer.setScaleY(scale);

            ViewGroup.LayoutParams frameParams = tableScaleFrame.getLayoutParams();

            frameParams.width = Math.round(originalWidth * scale);
            frameParams.height = Math.round(originalHeight * scale);

            tableScaleFrame.setLayoutParams(frameParams);

            ViewGroup.LayoutParams scrollParams = tableVerticalScroll.getLayoutParams();

            scrollParams.width = frameParams.width;

            tableVerticalScroll.setLayoutParams(scrollParams);

            tableFitApplied = true;

            fitTableButton.setImageResource(R.drawable.baseline_zoom_in);
            fitTableButton.setContentDescription("Reset table zoom");
        });
    }

    private void confirmDeleteRow(ChoreoRow row) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Count " + row.getCountLabel())
                .setMessage(
                        "This will delete the entire count, including all " +
                                "attacks, defenses, responses, and associated notes. " +
                                "This cannot be undone."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {
                        try {
                            database.runInTransaction(() -> {
                                database.choreoActionDao().deleteActionsForRow(row.getRowId());
                                database.choreoRowDao().delete(row);

                                recalculateCountLabels();
                            });

                            reloadTable();

                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    Toast.makeText(
                                            this,
                                            "Count deleted.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });

                        } catch (Exception e) {
                            Log.e("ChoreoForge", "Error deleting count", e);

                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    Toast.makeText(
                                            this,
                                            "Unable to delete count: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            });
                        }
                    });
                })
                .show();
    }

    private void confirmDeleteSequence(Sequence sequence) {
        if (sequences.size() <= 1) {
            Toast.makeText(
                    this,
                    "A scene must have at least one sequence.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Sequence")
                .setMessage(
                        "Are you sure you want to delete \"" +
                                sequence.getName() + "\"?\n\n" +
                                "This will permanently delete all counts, " +
                                "attacks, defenses, responses, and notes " +
                                "belonging to this sequence."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {
                        try {
                            database.runInTransaction(() -> {

                                List<ChoreoRow> rows =
                                        database.choreoRowDao().getRowsForSequence(sequence.getSequenceId());

                                for (ChoreoRow row : rows) {
                                    database.choreoActionDao().deleteActionsForRow(row.getRowId());

                                    database.choreoRowDao().delete(row);
                                }

                                database.sequenceDao().delete(sequence);

                                recalculateCountLabels();
                            });

                            List<Sequence> remainingSequences =
                                    database.sequenceDao().getSequencesForScene(sceneId);

                            if (!remainingSequences.isEmpty()) {
                                currentSequenceId =
                                        remainingSequences.get(remainingSequences.size() - 1).getSequenceId();
                            }

                            reloadTable();

                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    Toast.makeText(
                                            this,
                                            "Sequence deleted.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });

                        } catch (Exception e) {
                            Log.e("ChoreoForge", "Error deleting sequence", e);

                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    Toast.makeText(
                                            this,
                                            "Unable to delete sequence: " +
                                                    e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            });
                        }
                    });
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}