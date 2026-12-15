package com.example.choreoforge.scene;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.R;
import com.example.choreoforge.database.Scene;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class SceneAdapterTest {
    private Scene createScene(String name, String description, int fighters, String weapons) {
        return new Scene(name, description, fighters, weapons);
    }

    private SceneAdapter.SceneViewHolder createHolder(SceneAdapter adapter, Context context) {
        Context themedContext = new android.view.ContextThemeWrapper(context,
                com.google.android.material.R.style.Theme_MaterialComponents_DayNight_NoActionBar);

        RecyclerView parent = new RecyclerView(themedContext);
        parent.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(themedContext));

        SceneAdapter.SceneViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        assertNotNull(holder);

        return holder;
    }

    @Test
    public void initiallyHasNoScenes() {
        SceneAdapter adapter = new SceneAdapter(scene -> {});

        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void setScenesUpdatesItemCount() {
        SceneAdapter adapter = new SceneAdapter(scene -> {});

        List<Scene> scenes = Arrays.asList(
                createScene("CFTEST_SceneA", "First scene", 2, "Rapier"),
                createScene("CFTEST_SceneB", "Second scene", 3, "Unarmed")
        );

        adapter.setScenes(scenes);

        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void setScenesReplacesPreviousList() {
        SceneAdapter adapter = new SceneAdapter(scene -> {});

        adapter.setScenes(Arrays.asList(
                createScene("CFTEST_SceneA", "First scene", 2, "Rapier"),
                createScene("CFTEST_SceneB", "Second scene", 3, "Unarmed")
        ));

        adapter.setScenes(List.of(
                createScene("CFTEST_SceneC", "Third scene", 4, "Longsword")
        ));

        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void bindsSceneInformationToViews() {
        Context context = ApplicationProvider.getApplicationContext();

        Scene scene = createScene("CFTEST_Scene", "A choreography test scene", 3, "Rapier and dagger");

        SceneAdapter adapter = new SceneAdapter(item -> {});

        adapter.setScenes(List.of(scene));

        SceneAdapter.SceneViewHolder holder = createHolder(adapter, context);

        adapter.onBindViewHolder(holder, 0);

        TextView name = holder.itemView.findViewById(R.id.sceneName);
        TextView description = holder.itemView.findViewById(R.id.sceneDescription);
        TextView fighterCount = holder.itemView.findViewById(R.id.sceneFighterCount);
        TextView weapons = holder.itemView.findViewById(R.id.sceneWeaponClassification);

        assertEquals("CFTEST_Scene", name.getText().toString());
        assertEquals("A choreography test scene", description.getText().toString());
        assertEquals("Fighters / Actors: 3", fighterCount.getText().toString());
        assertEquals("Weapons: Rapier and dagger", weapons.getText().toString());

        assertEquals(View.VISIBLE, description.getVisibility());
    }

    @Test
    public void hidesDescriptionWhenNull() {
        Context context = ApplicationProvider.getApplicationContext();

        SceneAdapter adapter = new SceneAdapter(scene -> {});

        adapter.setScenes(List.of(createScene("CFTEST_NoDescription", null, 2, "Unarmed")));

        SceneAdapter.SceneViewHolder holder = createHolder(adapter, context);

        adapter.onBindViewHolder(holder, 0);

        TextView description = holder.itemView.findViewById(R.id.sceneDescription);

        assertEquals(View.GONE, description.getVisibility());
    }

    @Test
    public void hidesDescriptionWhenBlank() {
        Context context = ApplicationProvider.getApplicationContext();

        SceneAdapter adapter = new SceneAdapter(scene -> {});

        adapter.setScenes(List.of(createScene("CFTEST_BlankDescription", "   ", 2, "Unarmed")));

        SceneAdapter.SceneViewHolder holder = createHolder(adapter, context);

        adapter.onBindViewHolder(holder, 0);

        TextView description = holder.itemView.findViewById(R.id.sceneDescription);

        assertEquals(View.GONE, description.getVisibility());
    }

    @Test
    public void clickingSceneCallsListenerWithCorrectScene() {
        Context context = ApplicationProvider.getApplicationContext();

        Scene scene = createScene("CFTEST_ClickScene", "Click test", 2, "Rapier");

        AtomicReference<Scene> clickedScene = new AtomicReference<>();

        SceneAdapter adapter = new SceneAdapter(clickedScene::set);

        adapter.setScenes(List.of(scene));

        SceneAdapter.SceneViewHolder holder = createHolder(adapter, context);

        adapter.onBindViewHolder(holder, 0);

        holder.itemView.performClick();

        assertNotNull(clickedScene.get());

        assertEquals("CFTEST_ClickScene", clickedScene.get().getName());

        assertSame(clickedScene.get(), scene);
    }

    @Test
    public void supportsEmptySceneListAfterPreviouslyHavingItems() {
        SceneAdapter adapter = new SceneAdapter(scene -> {});

        adapter.setScenes(List.of(createScene("CFTEST_Scene", "Test", 2, "Unarmed")));

        assertEquals(1, adapter.getItemCount());

        adapter.setScenes(new ArrayList<>());

        assertEquals(0, adapter.getItemCount());
    }
}