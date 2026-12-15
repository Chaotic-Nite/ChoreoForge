package com.example.choreoforge.scene;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CombatantManagementActivity extends AppCompatActivity {

    private ChoreoForgeDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int sceneId;

    private LinearLayout combatantContainer;
    private Button addCombatantButton;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_combatant_management);

        WindowInsetsHelper.apply(findViewById(R.id.combatantManagementRoot), getWindow());

        database = DatabaseProvider.getDatabase(this);

        sceneId = getIntent().getIntExtra("sceneId", -1);

        combatantContainer = findViewById(R.id.combatantContainer);
        addCombatantButton = findViewById(R.id.btnAddCombatant);
        saveButton = findViewById(R.id.btnSaveCombatants);

        ImageButton backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(view -> finish());

        addCombatantButton.setOnClickListener(view -> addCombatant());

        saveButton.setOnClickListener(view -> saveCombatants());

        if (sceneId == -1) {
            finish();
            return;
        }

        loadCombatants();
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

    private void loadCombatants() {
        executor.execute(() -> {

            List<Combatant> combatants = database.combatantDao()
                            .getCombatantsForScene(sceneId);

            Map<Integer, Boolean> deletableStatus = new java.util.HashMap<>();

            for (Combatant combatant : combatants) {
                int actionCount = database.choreoActionDao()
                                .countActionsForCombatantInScene(
                                        combatant.getCombatantId(),
                                        sceneId
                                );

                deletableStatus.put(
                        combatant.getCombatantId(),
                        actionCount == 0
                );
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                displayCombatants(combatants, deletableStatus);
            });
        });
    }

    private void displayCombatants(List<Combatant> combatants, Map<Integer, Boolean> deletableStatus) {
        combatantContainer.removeAllViews();

        if (combatants == null || combatants.isEmpty()) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText(
                    "No combatants have been assigned yet.\n" +
                            "Add a combatant to begin building this scene."
            );
            emptyMessage.setTextSize(14);
            emptyMessage.setTextColor(
                    getResources().getColor(R.color.choreo_muted, getTheme())
            );
            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(dp(20), dp(28), dp(20), dp(28));

            GradientDrawable background = new GradientDrawable();

            background.setColor(getResources().getColor(R.color.choreo_card, getTheme()));
            background.setCornerRadius(dp(16));
            background.setStroke(dp(1), getResources().getColor(R.color.choreo_border, getTheme()));

            emptyMessage.setBackground(background);

            combatantContainer.addView(emptyMessage);
            return;
        }

        for (Combatant combatant : combatants) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(12), dp(6), dp(12));

            GradientDrawable cardBackground = new GradientDrawable();

            cardBackground.setColor(getResources().getColor(R.color.choreo_card, getTheme()));
            cardBackground.setCornerRadius(dp(14));
            cardBackground.setStroke(dp(1), getResources().getColor(R.color.choreo_border, getTheme()));

            row.setBackground(cardBackground);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

            rowParams.bottomMargin = dp(10);
            row.setLayoutParams(rowParams);

            TextView letterView = new TextView(this);
            letterView.setText(combatant.getLetter());
            letterView.setTextSize(15);
            letterView.setTypeface(null, android.graphics.Typeface.BOLD);
            letterView.setTextColor(getResources().getColor(R.color.choreo_purple, getTheme()));
            letterView.setGravity(Gravity.CENTER);

            android.graphics.drawable.GradientDrawable badgeBackground =
                    new android.graphics.drawable.GradientDrawable();

            badgeBackground.setColor(getResources().getColor(R.color.choreo_lavender, getTheme()));
            badgeBackground.setCornerRadius(dp(10));

            letterView.setBackground(badgeBackground);

            LinearLayout.LayoutParams letterParams = new LinearLayout.LayoutParams(dp(38), dp(38));

            letterParams.setMargins(0, 0, dp(8), 0);

            EditText nameInput = new EditText(this);
            nameInput.setSingleLine(true);
            nameInput.setText(combatant.getName());
            nameInput.setHint("Name");
            nameInput.setTextSize(13);
            nameInput.setTextColor(getResources().getColor(R.color.choreo_text, getTheme()));
            nameInput.setHintTextColor(getResources().getColor(R.color.choreo_muted, getTheme()));
            nameInput.setBackgroundTintList(
                    ColorStateList.valueOf(getResources().getColor(R.color.choreo_lavender_border, getTheme()))
            );
            nameInput.setPadding(dp(4), dp(6), dp(4), dp(6));
            nameInput.setTag(combatant);

            LinearLayout.LayoutParams nameParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1.1f
                    );

            EditText weaponInput = new EditText(this);
            weaponInput.setSingleLine(true);
            weaponInput.setText(combatant.getWeaponClassification());
            weaponInput.setHint("Weapon");
            weaponInput.setTextSize(13);
            weaponInput.setTextColor(getResources().getColor(R.color.choreo_text, getTheme()));
            weaponInput.setHintTextColor(getResources().getColor(R.color.choreo_muted, getTheme()));
            weaponInput.setBackgroundTintList(
                    ColorStateList.valueOf(getResources().getColor(R.color.choreo_lavender_border, getTheme()))
            );
            weaponInput.setPadding(dp(4), dp(6), dp(4), dp(6));

            LinearLayout.LayoutParams weaponParams =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);

            row.addView(letterView, letterParams);
            row.addView(nameInput, nameParams);
            row.addView(weaponInput, weaponParams);

            if (Boolean.TRUE.equals(deletableStatus.get(combatant.getCombatantId()))) {
                ImageButton deleteButton = createDeleteButton(combatant);

                LinearLayout.LayoutParams deleteParams =
                        new LinearLayout.LayoutParams(dp(40), dp(40));

                row.addView(deleteButton, deleteParams);
            }

            combatantContainer.addView(row);
        }
    }

    @NonNull
    private ImageButton createDeleteButton(Combatant combatant) {
        ImageButton deleteButton = new ImageButton(this);

        deleteButton.setImageResource(android.R.drawable.ic_menu_delete);
        deleteButton.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
        deleteButton.setPadding(dp(8), dp(8), dp(8), dp(8));
        deleteButton.setImageTintList(
                ColorStateList.valueOf(getResources().getColor(R.color.choreo_muted, getTheme()))
        );

        TypedValue outValue = new TypedValue();

        getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, outValue, true);

        deleteButton.setBackgroundResource(outValue.resourceId);
        deleteButton.setContentDescription("Delete " + combatant.getName());
        deleteButton.setOnClickListener(view -> confirmDeleteCombatant(combatant));

        return deleteButton;
    }

    private void saveCombatants() {
        List<Combatant> combatantsToSave = new ArrayList<>();
        List<String> namesToSave = new ArrayList<>();
        List<String> weaponsToSave = new ArrayList<>();


        for (int i = 0; i < combatantContainer.getChildCount(); i++) {
            if (!(combatantContainer.getChildAt(i) instanceof LinearLayout)) {
                continue;
            }

            LinearLayout row = (LinearLayout) combatantContainer.getChildAt(i);

            if (row.getChildCount() < 3) {
                continue;
            }

            EditText nameInput = (EditText) row.getChildAt(1);
            EditText weaponInput = (EditText) row.getChildAt(2);
            Combatant combatant = (Combatant) nameInput.getTag();
            String name = nameInput.getText().toString().trim();
            String weapon = weaponInput.getText().toString().trim();

            if (name.isEmpty()) {
                name = "Combatant " + combatant.getLetter();
            }

            if (weapon.isEmpty()) {
                weapon = "Unspecified";
            }

            combatantsToSave.add(combatant);
            namesToSave.add(name);
            weaponsToSave.add(weapon);
        }

        saveButton.setEnabled(false);

        executor.execute(() -> {

            for (int i = 0; i < combatantsToSave.size(); i++) {

                Combatant combatant = combatantsToSave.get(i);
                combatant.setName(namesToSave.get(i));
                combatant.setWeaponClassification(weaponsToSave.get(i));

                database.combatantDao().update(combatant);
            }

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                saveButton.setEnabled(true);

                Toast.makeText(this, "Combatants saved", Toast.LENGTH_SHORT).show();

                loadCombatants();
            });
        });
    }

    private void addCombatant() {
        addCombatantButton.setEnabled(false);

        executor.execute(() -> {
            List<Combatant> combatants = database.combatantDao()
                    .getCombatantsForScene(sceneId);

            Set<String> existingLetters = new HashSet<>();
            int nextPosition = 0;

            for (Combatant existing : combatants) {
                existingLetters.add(existing.getLetter());
                nextPosition = Math.max(nextPosition, existing.getPosition() + 1);
            }

            int letterPosition = 0;
            String letter;

            do {
                letter = getCombatantLetter(letterPosition);
                letterPosition++;

            } while (existingLetters.contains(letter));

            Scene scene =
                    database.sceneDao()
                            .getSceneById(sceneId);

            Combatant combatant = getCombatant(scene, letter, nextPosition);

            database.combatantDao().insert(combatant);

            if (scene != null) {

                scene.setNumberOfFighters(
                        Math.max(scene.getNumberOfFighters(), combatants.size() + 1)
                );

                database.sceneDao().update(scene);
            }

            String addedLetter = letter;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                addCombatantButton.setEnabled(true);

                Toast.makeText(
                        this,
                        "Combatant " + addedLetter + " added",
                        Toast.LENGTH_SHORT
                ).show();

                loadCombatants();
            });
        });
    }

    @NonNull
    private Combatant getCombatant(Scene scene, String letter, int nextPosition) {
        String weaponClassification = "Unspecified";

        if (scene != null) {
            if (scene.getWeaponClassification() != null) {
                weaponClassification = scene.getWeaponClassification();
            }
        }

        return new Combatant(
                sceneId,
                letter,
                "Combatant " + letter,
                weaponClassification,
                nextPosition
        );
    }

    private void confirmDeleteCombatant(Combatant combatant) {
        new AlertDialog.Builder(this)

                .setTitle("Delete Combatant")
                .setMessage("Are you sure you want to delete " + combatant.getName() + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {
                        int actionCount = database.choreoActionDao()
                                        .countActionsForCombatantInScene(
                                                combatant.getCombatantId(),
                                                sceneId
                                        );

                        if (actionCount > 0) {

                            runOnUiThread(() -> {

                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                Toast.makeText(
                                        this,
                                        "This combatant cannot be deleted because " +
                                                "they are used in this choreography.",
                                        Toast.LENGTH_LONG
                                ).show();
                            });

                            return;
                        }

                        database.combatantDao().delete(combatant);

                        List<Combatant> remaining = database.combatantDao()
                                .getCombatantsForScene(sceneId);

                        Scene scene = database.sceneDao()
                                .getSceneById(sceneId);

                        if (scene != null) {
                            scene.setNumberOfFighters(remaining.size());
                            database.sceneDao().update(scene);
                        }

                        runOnUiThread(() -> {

                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            
                            Toast.makeText(this, "Combatant deleted", Toast.LENGTH_SHORT).show();
                            loadCombatants();
                        });
                    });
                }).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        executor.shutdown();
    }
}