package com.example.choreoforge.movement;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementConnection;
import com.example.choreoforge.database.movement.MovementTemplate;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageMovementResponsesActivity extends AppCompatActivity {

    private LinearLayout responseCheckboxContainer;
    private TextView responseScreenTitle;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Set<Integer> selectedResponses = new HashSet<>();

    private int sourceTemplateId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_movement_responses);

        WindowInsetsHelper.apply(findViewById(R.id.manageResponsesRoot), getWindow());

        responseCheckboxContainer = findViewById(R.id.responseCheckboxContainer);

        responseScreenTitle = findViewById(R.id.responseScreenTitle);

        ImageButton backButton = findViewById(R.id.btnBack);
        backButton.setOnClickListener(view -> finish());

        Button saveButton = findViewById(R.id.btnSaveResponses);
        Button cancelButton = findViewById(R.id.btnCancelResponses);

        sourceTemplateId = getIntent().getIntExtra("templateId", -1);

        if (sourceTemplateId == -1) {
            finish();
            return;
        }

        saveButton.setOnClickListener(v -> saveResponses());

        cancelButton.setOnClickListener(v -> finish());

        loadResponses();
    }

    private void loadResponses() {
        executor.execute(() -> {
            List<MovementTemplate> templates =
                    DatabaseProvider.getDatabase(this)
                            .movementTemplateDao()
                            .getAllTemplates();

            List<MovementConnection> connections =
                    DatabaseProvider.getDatabase(this)
                            .movementConnectionDao()
                            .getConnectionsByType(sourceTemplateId, "Response");

            MovementTemplate source =
                    DatabaseProvider.getDatabase(this)
                            .movementTemplateDao()
                            .getTemplateById(sourceTemplateId);

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (source == null) {
                    finish();
                    return;
                }

                responseCheckboxContainer.removeAllViews();
                selectedResponses.clear();

                for (MovementConnection connection : connections) {
                    selectedResponses.add(connection.getResponseTemplateId());
                }

                responseScreenTitle.setText("Responses for " + source.getName());

                for (MovementTemplate template : templates) {
                    if (template.getTemplateId() == sourceTemplateId) {
                        continue;
                    }

                    CheckBox checkBox = new CheckBox(this);

                    checkBox.setText(template.getName() + "  ·  " + template.getCategory());

                    checkBox.setTextSize(14);
                    checkBox.setTextColor(getColor(R.color.choreo_text));
                    checkBox.setButtonTintList(ColorStateList.valueOf(getColor(R.color.choreo_purple)));

                    checkBox.setPadding(dp(10), dp(8), dp(10), dp(8));
                    checkBox.setMinHeight(dp(52));
                    checkBox.setChecked(selectedResponses.contains(template.getTemplateId()));

                    checkBox.setTag(template.getTemplateId());

                    responseCheckboxContainer.addView(checkBox);
                }
            });
        });
    }

    private void saveResponses() {
        Set<Integer> updatedResponses = new HashSet<>();

        for (int i = 0; i < responseCheckboxContainer.getChildCount(); i++) {

            CheckBox checkBox = (CheckBox) responseCheckboxContainer.getChildAt(i);

            if (checkBox.isChecked()) {
                updatedResponses.add((Integer) checkBox.getTag());
            }
        }

        executor.execute(() -> {
            try {
                DatabaseProvider.getDatabase(this)
                        .movementConnectionDao()
                        .replaceResponsesForTemplate(sourceTemplateId, new java.util.ArrayList<>(updatedResponses));

                runOnUiThread(() -> {
                    Toast.makeText(this, "Suggested responses updated.", Toast.LENGTH_SHORT).show();

                    finish();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Unable to save suggested responses.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}