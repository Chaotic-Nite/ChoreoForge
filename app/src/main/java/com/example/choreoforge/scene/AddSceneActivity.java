package com.example.choreoforge.scene;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddSceneActivity extends AppCompatActivity {

    private ChoreoForgeDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int sceneId = -1;

    private TextView screenTitle;
    private EditText inputSceneName;
    private EditText inputSceneDescription;
    private EditText inputNumberOfFighters;
    private EditText inputWeaponClassification;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_scene);

        WindowInsetsHelper.apply(findViewById(R.id.sceneFormRoot), getWindow());

        database = DatabaseProvider.getDatabase(this);

        sceneId = getIntent().getIntExtra("sceneId", -1);

        screenTitle = findViewById(R.id.sceneFormTitle);
        inputSceneName = findViewById(R.id.inputSceneName);
        inputSceneDescription = findViewById(R.id.inputSceneDescription);
        inputNumberOfFighters = findViewById(R.id.inputNumberOfFighters);
        inputWeaponClassification = findViewById(R.id.inputWeaponClassification);

        ImageButton backButton = findViewById(R.id.btnBack);
        backButton.setOnClickListener(view -> finish());

        saveButton = findViewById(R.id.btnSaveScene);
        Button cancelButton = findViewById(R.id.btnCancelScene);

        inputWeaponClassification.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

                if (imm != null) {
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }

                view.clearFocus();
                return true;
            }

            return false;
        });

        if (sceneId != -1) {
            screenTitle.setText("Edit Scene");
            saveButton.setText("Save Changes");
            loadScene();
        }

        saveButton.setOnClickListener(view -> saveScene());
        cancelButton.setOnClickListener(view -> finish());
    }

    private void loadScene() {

        executor.execute(() -> {

            Scene scene = database.sceneDao().getSceneById(sceneId);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (scene == null) {
                    Toast.makeText(
                            this,
                            "Scene could not be found",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                    return;
                }

                inputSceneName.setText(scene.getName());
                inputSceneDescription.setText(scene.getDescription());
                inputNumberOfFighters.setText(String.valueOf(scene.getNumberOfFighters()));
                inputWeaponClassification.setText(scene.getWeaponClassification());
            });
        });
    }

    private void saveScene() {

        String name = inputSceneName.getText().toString().trim();
        String description = inputSceneDescription.getText().toString().trim();
        String fighterText = inputNumberOfFighters.getText().toString().trim();
        String weaponClassification = inputWeaponClassification.getText().toString().trim();

        if (name.isEmpty()) {
            inputSceneName.setError("Scene name is required");
            inputSceneName.requestFocus();
            return;
        }

        if (fighterText.isEmpty()) {
            inputNumberOfFighters.setError("Enter the number of combatants");
            inputNumberOfFighters.requestFocus();
            return;
        }

        int numberOfFighters;

        try {
            numberOfFighters = Integer.parseInt(fighterText);

            if (numberOfFighters < 1) {
                inputNumberOfFighters.setError("There must be at least one combatant");
                inputNumberOfFighters.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            inputNumberOfFighters.setError("Enter a valid number");
            inputNumberOfFighters.requestFocus();
            return;
        }

        if (weaponClassification.isEmpty()) {
            inputWeaponClassification.setError("Weapon classification is required");
            inputWeaponClassification.requestFocus();
            return;
        }

        saveButton.setEnabled(false);

        executor.execute(() -> {

            final boolean isNewScene = sceneId == -1;

            int savedSceneId;

            if (isNewScene) {

                Scene scene = new Scene(
                        name,
                        description,
                        numberOfFighters,
                        weaponClassification
                );

                long insertedId = database.sceneDao().insert(scene);

                savedSceneId = (int) insertedId;

            } else {

                Scene scene = database.sceneDao().getSceneById(sceneId);

                if (scene == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(
                                this,
                                "Scene could not be found",
                                Toast.LENGTH_SHORT
                        ).show();

                        saveButton.setEnabled(true);
                    });

                    return;
                }

                scene.setName(name);
                scene.setDescription(description);
                scene.setNumberOfFighters(numberOfFighters);
                scene.setWeaponClassification(weaponClassification);

                database.sceneDao().update(scene);

                savedSceneId = sceneId;
            }

            database.runInTransaction(() ->
                    createMissingCombatants(savedSceneId, numberOfFighters, weaponClassification)
            );

            runOnUiThread(() -> {

                Toast.makeText(
                        this,
                        isNewScene ? "Scene saved" : "Scene updated",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            });
        });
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

    private void createMissingCombatants(int sceneId, int numberOfFighters, String weaponClassification) {
        List<Combatant> existingCombatants = database.combatantDao().getCombatantsForScene(sceneId);

        Set<String> existingLetters = new HashSet<>();

        for (Combatant combatant : existingCombatants) {
            existingLetters.add(combatant.getLetter());
        }

        for (int i = 0; i < numberOfFighters; i++) {

            String letter = getCombatantLetter(i);

            if (!existingLetters.contains(letter)) {
                Combatant combatant = new Combatant(sceneId, letter, "Combatant " + letter,
                        weaponClassification, i);

                database.combatantDao().insert(combatant);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}