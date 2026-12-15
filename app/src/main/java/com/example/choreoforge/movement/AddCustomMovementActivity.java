package com.example.choreoforge.movement;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementTemplate;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddCustomMovementActivity extends AppCompatActivity {

    private EditText inputMovementName;
    private EditText inputMovementDescription;
    private EditText inputMovementNotes;

    private Spinner spinnerMovementCategory;

    private CheckBox checkEdgeCheck;
    private CheckBox checkOffHand;

    private Button saveButton;

    private ExecutorService executorService;

    private MovementTemplate existingTemplate;
    private int editTemplateId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_custom_movement);

        WindowInsetsHelper.apply(findViewById(R.id.customMovementRoot), getWindow());

        executorService = Executors.newSingleThreadExecutor();

        inputMovementName = findViewById(R.id.inputMovementName);
        inputMovementDescription = findViewById(R.id.inputMovementDescription);
        inputMovementNotes = findViewById(R.id.inputMovementNotes);

        spinnerMovementCategory = findViewById(R.id.spinnerMovementCategory);

        checkEdgeCheck = findViewById(R.id.checkEdgeCheck);
        checkOffHand = findViewById(R.id.checkOffHand);

        ImageButton backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(view -> finish());

        saveButton = findViewById(R.id.btnSaveMovement);
        Button cancelButton = findViewById(R.id.btnCancelMovement);

        setupCategories();

        inputMovementNotes.setImeOptions(EditorInfo.IME_ACTION_DONE);

        inputMovementNotes.setOnEditorActionListener((view, actionId, event) -> {

            if (actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

                if (imm != null) {
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }

                view.clearFocus();
                return true;
            }

            return false;
        });

        saveButton.setOnClickListener(v -> saveMovement());

        cancelButton.setOnClickListener(v -> finish());

        editTemplateId = getIntent().getIntExtra("editTemplateId", -1);

        if (editTemplateId != -1) {
            loadMovementForEditing();
        }
    }

    private void setupCategories() {
        String[] categories = {
                "Attack",
                "Defense",
                "Footwork",
                "Blade Action",
                "General"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerMovementCategory.setAdapter(adapter);
    }

    private void loadMovementForEditing() {

        saveButton.setText("Loading...");

        executorService.execute(() -> {
            MovementTemplate template = DatabaseProvider
                    .getDatabase(this)
                    .movementTemplateDao()
                    .getTemplateById(editTemplateId);

            runOnUiThread(() -> {
                if (template == null || !template.isCustom()) {
                    Toast.makeText(
                            this,
                            "Custom movement could not be found.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                    return;
                }

                existingTemplate = template;

                inputMovementName.setText(template.getName());
                inputMovementDescription.setText(template.getDescription());
                inputMovementNotes.setText(template.getUsageNotes());

                int categoryPosition = ((ArrayAdapter<String>)
                        spinnerMovementCategory.getAdapter())
                        .getPosition(template.getCategory());

                if (categoryPosition >= 0) {
                    spinnerMovementCategory.setSelection(categoryPosition);
                }

                checkEdgeCheck.setChecked(template.isRequiresEdgeCheck());
                checkOffHand.setChecked(template.isSupportsOffHand());

                saveButton.setText("Update Movement");
            });
        });
    }

    private void saveMovement() {

        String name = inputMovementName.getText().toString().trim();
        String description = inputMovementDescription.getText().toString().trim();
        String notes = inputMovementNotes.getText().toString().trim();

        String category = spinnerMovementCategory.getSelectedItem().toString();

        if (name.isEmpty()) {
            inputMovementName.setError("Movement name is required");
            return;
        }

        if (description.isEmpty()) {
            inputMovementDescription.setError("Description is required");
            return;
        }

        if (editTemplateId != -1 && existingTemplate == null) {
            Toast.makeText(
                    this,
                    "Movement is still loading.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        MovementTemplate template;

        if (existingTemplate != null) {
            template = existingTemplate;

            template.setName(name);
            template.setDescription(description);
            template.setCategory(category);
            template.setUsageNotes(notes.isEmpty() ? null : notes);
            template.setRequiresEdgeCheck(checkEdgeCheck.isChecked());
            template.setSupportsOffHand(checkOffHand.isChecked());

        } else {
            template = new MovementTemplate(
                    name,
                    description,
                    category,
                    checkEdgeCheck.isChecked(),
                    checkOffHand.isChecked(),
                    notes.isEmpty() ? null : notes,
                    true
            );
        }

        saveButton.setEnabled(false);

        executorService.execute(() -> {
            if (existingTemplate != null) {
                DatabaseProvider.getDatabase(this)
                        .movementTemplateDao()
                        .update(template);
            } else {
                DatabaseProvider.getDatabase(this)
                        .movementTemplateDao()
                        .insert(template);
            }

            runOnUiThread(() -> {

                Toast.makeText(
                        this,
                        existingTemplate != null ? "Movement updated successfully"
                                : "Movement saved successfully",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executorService != null) {
            executorService.shutdown();
        }
    }
}