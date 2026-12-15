package com.example.choreoforge.movement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementConnection;
import com.example.choreoforge.database.movement.MovementTemplate;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MovementDetailActivity extends AppCompatActivity {

    private TextView detailName;
    private TextView detailCategory;
    private TextView detailDescription;
    private TextView detailUsageNotes;
    private TextView detailEdgeCheck;
    private TextView detailOffHand;
    private TextView noResponses;

    private ImageButton btnEditMovement;

    private Button btnManageResponses;

    private MovementTemplate currentTemplate;

    private int templateId;

    private LinearLayout responseContainer;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private ChoreoForgeDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movement_detail);

        WindowInsetsHelper.apply(findViewById(R.id.movementDetailRoot), getWindow());

        database = DatabaseProvider.getDatabase(this);

        detailName = findViewById(R.id.detailName);
        detailCategory = findViewById(R.id.detailCategory);
        detailDescription = findViewById(R.id.detailDescription);
        detailUsageNotes = findViewById(R.id.detailUsageNotes);
        detailEdgeCheck = findViewById(R.id.detailEdgeCheck);
        detailOffHand = findViewById(R.id.detailOffHand);

        noResponses = findViewById(R.id.noResponses);
        responseContainer = findViewById(R.id.responseContainer);

        ImageButton backButton = findViewById(R.id.btnBack);
        btnEditMovement = findViewById(R.id.btnEditScene);

        backButton.setOnClickListener(view -> finish());

        btnEditMovement.setOnClickListener(v -> {
            if (currentTemplate != null && currentTemplate.isCustom()) {
                Intent intent = new Intent(this, AddCustomMovementActivity.class);
                intent.putExtra("editTemplateId", currentTemplate.getTemplateId());
                startActivity(intent);
            }
        });

        btnManageResponses = findViewById(R.id.btnManageResponses);

        btnManageResponses.setVisibility(View.GONE);

        btnManageResponses.setOnClickListener(v -> {

            if (currentTemplate != null && currentTemplate.isCustom()) {
                Intent intent = new Intent(this, ManageMovementResponsesActivity.class);

                intent.putExtra("templateId", currentTemplate.getTemplateId());

                startActivity(intent);
            }
        });

        templateId = getIntent().getIntExtra("templateId", -1);

        if (templateId == -1) {
            finish();
        }
    }

    private void loadMovement(int templateId) {
        executor.execute(() -> {
            MovementTemplate template = database.movementTemplateDao().getTemplateById(templateId);

            if (template == null) {
                runOnUiThread(this::finish);
                return;
            }

            List<MovementConnection> connections =
                    database.movementConnectionDao().getConnectionsForTemplate(templateId);

            runOnUiThread(() -> displayMovement(template, connections));
        });
    }

    private void displayMovement(MovementTemplate template, List<MovementConnection> connections) {
        currentTemplate = template;
        btnEditMovement.setVisibility(template.isCustom() ? View.VISIBLE : View.GONE);
        btnManageResponses.setVisibility(template.isCustom() ? View.VISIBLE : View.GONE);
        detailName.setText(template.getName());
        detailCategory.setText(template.getCategory());
        detailDescription.setText(emptyText(template.getDescription(), "No description available."));
        detailUsageNotes.setText(emptyText(template.getUsageNotes(), "No additional usage notes."));
        detailEdgeCheck.setText(template.isRequiresEdgeCheck() ? "Edge check: Required" : "Edge check: Not specified");
        detailOffHand.setText(template.isSupportsOffHand() ? "Off-hand use: Supported" : "Off-hand use: Not currently specified");

        displayResponses(connections);
    }

    private void displayResponses(List<MovementConnection> connections) {
        responseContainer.removeAllViews();

        if (connections == null || connections.isEmpty()) {
            noResponses.setVisibility(View.VISIBLE);
            return;
        }

        noResponses.setVisibility(View.GONE);

        for (MovementConnection connection : connections) {
            executor.execute(() -> {
                MovementTemplate response =
                        database.movementTemplateDao().getTemplateById(connection.getResponseTemplateId());

                if (response == null) {
                    return;
                }

                runOnUiThread(() -> addResponseCard(response));
            });
        }
    }

    private void addResponseCard(MovementTemplate response) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(13));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 0, 0, dp(10));

        card.setLayoutParams(params);
        card.setBackgroundResource(R.drawable.bg_movement_card);
        card.setClickable(true);
        card.setFocusable(true);

        TextView name = new TextView(this);
        name.setText(response.getName());
        name.setTextSize(15);
        name.setTextColor(getColor(R.color.choreo_text));
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView category = new TextView(this);
        category.setText(response.getCategory());
        category.setTextSize(11);
        category.setTextColor(getColor(R.color.choreo_purple));

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        categoryParams.topMargin = dp(5);
        category.setLayoutParams(categoryParams);

        card.addView(name);
        card.addView(category);

        card.setOnClickListener(view -> {
            Intent intent = new Intent(this, MovementDetailActivity.class);
            intent.putExtra("templateId", response.getTemplateId());
            startActivity(intent);
        });

        responseContainer.addView(card);
    }

    private String emptyText(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (templateId != -1 && database != null) {
            loadMovement(templateId);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}