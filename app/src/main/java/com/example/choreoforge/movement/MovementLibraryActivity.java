package com.example.choreoforge.movement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.choreoforge.R;
import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.movement.MovementTemplate;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MovementLibraryActivity extends AppCompatActivity {

    private EditText searchInput;
    private Spinner categorySpinner;
    private RecyclerView movementRecyclerView;
    private TextView resultCount;

    private final List<MovementTemplate> allTemplates = new ArrayList<>();
    private final List<MovementTemplate> filteredTemplates = new ArrayList<>();

    private MovementTemplateAdapter adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private ChoreoForgeDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movement_library);

        WindowInsetsHelper.apply(findViewById(R.id.movementLibraryRoot), getWindow());

        searchInput = findViewById(R.id.searchInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        movementRecyclerView = findViewById(R.id.movementRecyclerView);
        resultCount = findViewById(R.id.resultCount);

        Button addCustomMovementButton = findViewById(R.id.btnAddCustomMovement);

        ImageButton backButton = findViewById(R.id.btnBack);
        backButton.setOnClickListener(view -> finish());

        addCustomMovementButton.setOnClickListener(v -> {
            Intent intent = new Intent(MovementLibraryActivity.this, AddCustomMovementActivity.class);

            startActivity(intent);
        });

        database = DatabaseProvider.getDatabase(this);

        setupRecyclerView();
        setupFilters();
        loadMovements();
    }

    private void setupRecyclerView() {
        movementRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MovementTemplateAdapter(filteredTemplates, this::openMovementDetails);

        movementRecyclerView.setAdapter(adapter);
    }

    private void setupFilters() {
        String[] categories = {
                "All Categories",
                "Attack",
                "Defense",
                "Footwork",
                "Blade Action",
                "General"
        };

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        categorySpinner.setAdapter(categoryAdapter);
        categorySpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        filterMovements();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterMovements();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        searchInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

                if (imm != null) {
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }

                view.clearFocus();
                return true;
            }

            return false;
        });
    }

    private void loadMovements() {
        executor.execute(() -> {

            List<MovementTemplate> templates = database.movementTemplateDao().getAllTemplates();

            runOnUiThread(() -> {
                allTemplates.clear();
                allTemplates.addAll(templates);
                filterMovements();
            });
        });
    }

    private void filterMovements() {
        String searchText = searchInput.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedCategory =
                categorySpinner.getSelectedItem() == null ? "All Categories" : categorySpinner.getSelectedItem().toString();

        filteredTemplates.clear();

        for (MovementTemplate template : allTemplates) {

            String name = template.getName() == null ? "" : template.getName().toLowerCase(Locale.ROOT);
            String description = template.getDescription() == null ? "" : template.getDescription().toLowerCase(Locale.ROOT);
            String category = template.getCategory() == null ? "" : template.getCategory();

            boolean matchesSearch =
                    name.contains(searchText) || description.contains(searchText);

            boolean matchesCategory =
                    selectedCategory.equals("All Categories") || category.equalsIgnoreCase(selectedCategory);

            if (matchesSearch && matchesCategory) {
                filteredTemplates.add(template);
            }
        }

        adapter.notifyDataSetChanged();

        resultCount.setText(filteredTemplates.size() + " movements");
    }

    private void openMovementDetails(MovementTemplate template) {
        Intent intent = new Intent(this, MovementDetailActivity.class);
        intent.putExtra("templateId", template.getTemplateId());

        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadMovements();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}