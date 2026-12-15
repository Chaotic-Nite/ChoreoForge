package com.example.choreoforge.sequence;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Sequence;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddSequenceActivity extends AppCompatActivity {

    private ChoreoForgeDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private int sceneId = -1;
    private int sequenceId = -1;

    private TextView screenTitle;
    private EditText inputSequenceName;
    private EditText inputSequenceDescription;
    private Button saveButton;
    private CheckBox checkboxContinueCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_sequence);

        database = DatabaseProvider.getDatabase(this);

        sceneId = getIntent().getIntExtra("sceneId", -1);
        sequenceId = getIntent().getIntExtra("sequenceId", -1);

        screenTitle = findViewById(R.id.sequenceFormTitle);
        inputSequenceName = findViewById(R.id.inputSequenceName);
        inputSequenceDescription = findViewById(R.id.inputSequenceDescription);
        saveButton = findViewById(R.id.btnSaveSequence);
        Button cancelButton = findViewById(R.id.btnCancelSequence);
        checkboxContinueCount = findViewById(R.id.checkboxContinueCount);

        if (sceneId == -1) {
            finish();
            return;
        }

        if (sequenceId != -1) {
            screenTitle.setText("Edit Fight Sequence");
            saveButton.setText("Save Changes");
            loadSequence();
        }

        saveButton.setOnClickListener(view -> saveSequence());
        cancelButton.setOnClickListener(view -> finish());
    }

    private void loadSequence() {
        executor.execute(() -> {
            Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (sequence == null ||
                        sequence.getSceneId() != sceneId) {

                    Toast.makeText(
                            this,
                            "Fight sequence could not be found",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                    return;
                }

                inputSequenceName.setText(sequence.getName());
                inputSequenceDescription.setText(sequence.getDescription());
                checkboxContinueCount.setChecked(sequence.isContinueCountFromPrevious());
            });
        });
    }

    private void saveSequence() {
        String name = inputSequenceName.getText().toString().trim();
        String description = inputSequenceDescription.getText().toString().trim();
        boolean continueCount = checkboxContinueCount.isChecked();

        if (name.isEmpty()) {
            inputSequenceName.setError("Sequence name is required");
            inputSequenceName.requestFocus();
            return;
        }

        saveButton.setEnabled(false);

        executor.execute(() -> {
            if (sequenceId == -1) {
                Sequence sequence = new Sequence(sceneId, name, description, 0);
                sequence.setContinueCountFromPrevious(continueCount);

                database.sequenceDao().insert(sequence);
            } else {

                Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

                if (sequence == null || sequence.getSceneId() != sceneId) {
                    runOnUiThread(() -> {
                        Toast.makeText(
                                this,
                                "Fight sequence could not be found",
                                Toast.LENGTH_SHORT
                        ).show();

                        saveButton.setEnabled(true);
                    });

                    return;
                }

                sequence.setName(name);
                sequence.setDescription(description);
                sequence.setContinueCountFromPrevious(continueCount);

                database.sequenceDao().update(sequence);
            }

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        sequenceId == -1 ? "Fight sequence saved" : "Fight sequence updated",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}