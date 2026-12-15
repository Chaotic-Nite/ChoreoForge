package com.example.choreoforge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.movement.MovementLibraryActivity;
import com.example.choreoforge.scene.AddSceneActivity;
import com.example.choreoforge.scene.SceneAdapter;
import com.example.choreoforge.scene.SceneDetailActivity;
import com.example.choreoforge.ui.WindowInsetsHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ChoreoForgeDatabase database;
    private SceneAdapter adapter;

    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        WindowInsetsHelper.apply(findViewById(R.id.main), getWindow());

        database = DatabaseProvider.getDatabase(this);
        RecyclerView sceneRecyclerView = findViewById(R.id.sceneRecyclerView);
        Button addSceneButton = findViewById(R.id.btnAddScene);
        Button movementLibraryButton = findViewById(R.id.btnMovementLibrary);

        sceneRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SceneAdapter(scene -> {
            Intent intent = new Intent(MainActivity.this, SceneDetailActivity.class);

            intent.putExtra("sceneId", scene.getSceneId());

            startActivity(intent);
        });

        adapter.setOnSceneDeleteListener(scene -> {
            databaseExecutor.execute(() -> {
                database.sceneDao().delete(scene);

                List<Scene> scenes = database.sceneDao().getAllScenes();

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        adapter.setScenes(scenes);
                    }
                });
            });
        });

        sceneRecyclerView.setAdapter(adapter);

        addSceneButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddSceneActivity.class);

            startActivity(intent);
        });

        movementLibraryButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MovementLibraryActivity.class);

            startActivity(intent);
        });
    }

    private void loadScenes() {
        databaseExecutor.execute(() -> {

            List<Scene> scenes = database.sceneDao().getAllScenes();

            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    adapter.setScenes(scenes);
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null) {
            loadScenes();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseExecutor.shutdown();
    }
}