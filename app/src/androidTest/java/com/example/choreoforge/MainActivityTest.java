package com.example.choreoforge;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Instrumentation;
import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.recyclerview.widget.RecyclerView;

import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.DatabaseProvider;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.movement.MovementLibraryActivity;
import com.example.choreoforge.scene.AddSceneActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    private ChoreoForgeDatabase getDatabase(Context context) {
        return DatabaseProvider.getDatabase(context);
    }

    private Scene createScene(Context context, String name) {
        Scene scene = new Scene(name, "CFTEST description", 2, "Unarmed");

        getDatabase(context).sceneDao().insert(scene);

        return scene;
    }

    private void waitForSceneCount(ActivityScenario<MainActivity> scenario, int expectedCount) {
        long timeout = System.currentTimeMillis() + 10000;
        boolean found = false;

        while (System.currentTimeMillis() < timeout) {
            final boolean[] matches = {false};

            scenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.sceneRecyclerView);

                if (recyclerView != null && recyclerView.getAdapter() != null) {
                    matches[0] = recyclerView.getAdapter().getItemCount() >= expectedCount;
                }
            });

            if (matches[0]) {
                found = true;
                break;
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                throw new AssertionError(e);
            }
        }

        assertTrue("Expected scenes were not loaded.", found);
    }

    private void verifyNavigation(ActivityScenario<MainActivity> scenario, Class<?> targetActivity, int buttonId) {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Instrumentation.ActivityMonitor monitor = instrumentation.addMonitor(targetActivity.getName(), null, false);

        scenario.onActivity(activity -> {
            android.view.View button = activity.findViewById(buttonId);

            assertNotNull(button);

            button.performClick();
        });

        android.app.Activity launchedActivity = instrumentation.waitForMonitorWithTimeout(monitor, 5000);
        instrumentation.removeMonitor(monitor);

        assertNotNull("Expected activity was not launched: " + targetActivity.getSimpleName(), launchedActivity);

        launchedActivity.finish();
    }

    @Test
    public void mainScreenDisplaysRequiredViews() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                assertNotNull(activity.findViewById(R.id.main));
                assertNotNull(activity.findViewById(R.id.sceneRecyclerView));
                assertNotNull(activity.findViewById(R.id.btnAddScene));
                assertNotNull(activity.findViewById(R.id.btnMovementLibrary));
            });
        }
    }

    @Test
    public void loadsExistingScenesIntoRecyclerView() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String sceneName = "CFTEST_Main_" + System.currentTimeMillis();

        createScene(context, sceneName);

        List<Scene> scenes = getDatabase(context).sceneDao().getAllScenes();

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            waitForSceneCount(scenario, scenes.size());

            scenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.sceneRecyclerView);

                assertNotNull(recyclerView.getAdapter());

                assertTrue(recyclerView.getAdapter().getItemCount() >= scenes.size());
            });
        }
    }

    @Test
    public void addSceneButtonOpensAddSceneActivity() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            verifyNavigation(scenario, AddSceneActivity.class, R.id.btnAddScene);
        }
    }

    @Test
    public void movementLibraryButtonOpensMovementLibraryActivity() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            verifyNavigation(scenario, MovementLibraryActivity.class, R.id.btnMovementLibrary);
        }
    }
}