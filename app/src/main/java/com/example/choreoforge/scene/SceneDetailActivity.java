package com.example.choreoforge.scene;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;
import com.example.choreoforge.export.SceneExcelExporter;
import com.example.choreoforge.export.SceneExportData;
import com.example.choreoforge.export.SceneExportManager;
import com.example.choreoforge.export.ScenePdfExporter;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SceneDetailActivity extends AppCompatActivity {

    private ChoreoForgeDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int sceneId;
    private TextView sceneName;
    private TextView sceneDescription;
    private TextView sceneCombatantInfo;

    private LinearLayout sequenceListContainer;

    private static final int REQUEST_EXPORT_PDF = 1;
    private static final int REQUEST_EXPORT_EXCEL = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scene_detail);

        WindowInsetsHelper.apply(findViewById(R.id.sceneDetailRoot), getWindow());

        database = DatabaseProvider.getDatabase(this);

        sceneId = getIntent().getIntExtra("sceneId", -1);

        sceneName = findViewById(R.id.sceneDetailName);
        sceneDescription = findViewById(R.id.sceneDetailDescription);
        sceneCombatantInfo = findViewById(R.id.sceneCombatantInfo);
        sequenceListContainer = findViewById(R.id.sequenceListContainer);

        ImageButton backButton = findViewById(R.id.btnBack);
        ImageButton editButton = findViewById(R.id.btnEditScene);

        Button manageCombatantsButton = findViewById(R.id.btnManageCombatants);
        Button openChoreographyButton = findViewById(R.id.btnOpenChoreography);
        Button exportSceneButton = findViewById(R.id.btnExportScene);

        backButton.setOnClickListener(view -> finish());

        editButton.setOnClickListener(view -> {

            Intent intent = new Intent(SceneDetailActivity.this,
                    AddSceneActivity.class);

            intent.putExtra("sceneId", sceneId);
            startActivity(intent);
        });

        manageCombatantsButton.setOnClickListener(view -> {

            Intent intent = new Intent(SceneDetailActivity.this,
                    CombatantManagementActivity.class);

            intent.putExtra("sceneId", sceneId);
            startActivity(intent);
        });

        openChoreographyButton.setOnClickListener(view -> openChoreography());
        exportSceneButton.setOnClickListener(view -> showExportOptions());

        if (sceneId == -1) {
            finish();
        }
    }

    private void openChoreography() {

        Intent intent = new Intent(SceneDetailActivity.this,
                ChoreographyEditorActivity.class);

        intent.putExtra("sceneId", sceneId);
        startActivity(intent);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void loadscene() {

        executor.execute(() -> {
            Scene scene = database.sceneDao().getSceneById(sceneId);

            List<Sequence> sequences = database.sequenceDao().getSequencesForScene(sceneId);

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (scene == null) {
                    finish();
                    return;
                }

                sceneName.setText(scene.getName());

                sceneDescription.setText(scene.getDescription());

                sceneCombatantInfo.setText(
                        "Combatants: " + scene.getNumberOfFighters() +
                                " | " + scene.getWeaponClassification()
                );

                displaySequences(sequences);
            });
        });
    }

    private void displaySequences(List<Sequence> sequences) {
        sequenceListContainer.removeAllViews();

        if (sequences == null || sequences.isEmpty()) {
            TextView emptyMessage = new TextView(this);

            emptyMessage.setText(
                    "No sequences have been created yet.\n Open Choreography to begin building this scene.");

            emptyMessage.setTextSize(14);
            emptyMessage.setTextColor(getResources().getColor(R.color.choreo_muted, getTheme()));
            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(dp(20), dp(28), dp(20), dp(28));
            GradientDrawable emptyBackground = new GradientDrawable();
            emptyBackground.setColor(getResources().getColor(R.color.choreo_card, getTheme()));
            emptyBackground.setCornerRadius(dp(16));
            emptyBackground.setStroke(dp(1), getResources().getColor(R.color.choreo_border, getTheme()));

            emptyMessage.setBackground(emptyBackground);

            sequenceListContainer.addView(emptyMessage);

            return;
        }

        for (Sequence sequence : sequences) {
            LinearLayout sequenceItem = new LinearLayout(this);

            sequenceItem.setOrientation(LinearLayout.VERTICAL);

            sequenceItem.setPadding(dp(16), dp(15), dp(16), dp(15));

            GradientDrawable background = new GradientDrawable();
            background.setColor(getResources().getColor(R.color.choreo_card, getTheme()));
            background.setCornerRadius(dp(15));
            background.setStroke(dp(1), getResources().getColor(R.color.choreo_border, getTheme()));
            sequenceItem.setBackground(background);

            sequenceItem.setClickable(true);
            sequenceItem.setFocusable(true);

            LinearLayout.LayoutParams itemParams =
                    new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

            itemParams.bottomMargin = dp(10);

            sequenceItem.setLayoutParams(itemParams);

            TextView name = new TextView(this);

            name.setText(sequence.getName());
            name.setTextSize(17);
            name.setTypeface(null, Typeface.BOLD);
            name.setTextColor(getResources().getColor(R.color.choreo_text, getTheme()));

            sequenceItem.addView(name);

            String description = sequence.getDescription();

            if (description != null && !description.trim().isEmpty()) {
                TextView descriptionText = new TextView(this);

                descriptionText.setText(description);
                descriptionText.setTextSize(13);

                descriptionText.setTextColor(getResources().getColor(R.color.choreo_muted, getTheme()));

                LinearLayout.LayoutParams descriptionParams =
                        new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

                descriptionParams.topMargin = dp(5);

                descriptionText.setLayoutParams(descriptionParams);

                sequenceItem.addView(descriptionText);
            }

            TextView openText = new TextView(this);

            openText.setText("View sequence  →");
            openText.setTextSize(13);
            openText.setTypeface(null, Typeface.BOLD);

            openText.setTextColor(getResources().getColor(R.color.choreo_purple, getTheme()));

            LinearLayout.LayoutParams openParams =
                    new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

            openParams.topMargin = dp(12);

            openText.setLayoutParams(openParams);
            sequenceItem.addView(openText);
            sequenceItem.setOnClickListener(view -> openChoreography());

            sequenceListContainer.addView(sequenceItem);
        }
    }

    private void showExportOptions() {
        executor.execute(() -> {
            Scene scene = database.sceneDao().getSceneById(sceneId);

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (scene == null) {
                    Toast.makeText(this, "Unable to find this scene.", Toast.LENGTH_SHORT).show();
                    return;
                }

                String filename = sanitizeFilename(scene.getName());

                String[] formats = {
                        "PDF Document",
                        "Excel Spreadsheet (.xlsx)"
                };

                new AlertDialog.Builder(this)
                        .setTitle("Export Entire Scene")
                        .setItems(formats, (dialog, which) -> {
                            if (which == 0) {
                                createExportFile("application/pdf", filename + ".pdf", REQUEST_EXPORT_PDF);
                            } else if (which == 1) {
                                createExportFile(
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                        filename + ".xlsx", REQUEST_EXPORT_EXCEL);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        });
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return "Scene";
        }

        return filename.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private void createExportFile(String mimeType, String fileName, int exportType) {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_TITLE, fileName);

        startActivityForResult(intent, exportType);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Uri destination = data.getData();

        if (requestCode == REQUEST_EXPORT_EXCEL) {
            exportExcel(destination);
        } else if (requestCode == REQUEST_EXPORT_PDF) {
            exportPdf(destination);
        }
    }

    private void exportExcel(Uri destination) {

        Toast.makeText(this, "Preparing scene spreadsheet...", Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            try {
                SceneExportManager manager = new SceneExportManager(database);
                SceneExportData exportData = manager.loadScene(sceneId);

                SceneExcelExporter exporter = new SceneExcelExporter();
                exporter.export(getContentResolver(), exportData, destination);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(this, "Scene spreadsheet exported successfully!", Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void exportPdf(Uri destination) {
        Toast.makeText(this, "Preparing scene PDF...", Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            try {
                SceneExportManager manager = new SceneExportManager(database);
                SceneExportData exportData = manager.loadScene(sceneId);
                ScenePdfExporter exporter = new ScenePdfExporter();

                exporter.export(
                        getContentResolver(),
                        exportData,
                        destination
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(this, "Scene PDF exported successfully!",  Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(this, "PDF export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (database != null && sceneId != -1) {
            loadscene();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}