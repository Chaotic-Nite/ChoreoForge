package com.example.choreoforge.dao;

import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.database.Scene;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SceneDaoTest extends BaseDaoTest {

    @Test
    public void insertAndRetrieveScene() {
        int id = createScene("Hamlet");

        Scene result = database.sceneDao().getSceneById(id);

        assertNotNull(result);
        assertEquals("Hamlet", result.getName());
        assertEquals("Test scene", result.getDescription());
        assertEquals(2, result.getNumberOfFighters());
        assertEquals("Rapier", result.getWeaponClassification());
    }

    @Test
    public void retrieveAllScenesInAlphabeticalOrder() {
        createScene("Macbeth");
        createScene("Hamlet");
        createScene("Romeo and Juliet");

        List<Scene> scenes = database.sceneDao().getAllScenes();

        assertEquals(3, scenes.size());
        assertEquals("Hamlet", scenes.get(0).getName());
        assertEquals("Macbeth", scenes.get(1).getName());
        assertEquals("Romeo and Juliet", scenes.get(2).getName());
    }

    @Test
    public void updateScene() {
        int id = createScene("Hamlet");

        Scene scene = database.sceneDao().getSceneById(id);

        scene.setName("Hamlet Revised");
        scene.setDescription("Updated description");
        scene.setNumberOfFighters(4);
        scene.setWeaponClassification("Longsword");

        database.sceneDao().update(scene);

        Scene updated = database.sceneDao().getSceneById(id);

        assertEquals("Hamlet Revised", updated.getName());
        assertEquals("Updated description", updated.getDescription());
        assertEquals(4, updated.getNumberOfFighters());
        assertEquals("Longsword", updated.getWeaponClassification());
    }

    @Test
    public void deleteScene() {
        int id = createScene("Hamlet");

        Scene scene = database.sceneDao().getSceneById(id);

        database.sceneDao().delete(scene);

        assertNull(database.sceneDao().getSceneById(id));
    }

    @Test
    public void searchScenesByName() {
        createScene("Hamlet");
        createScene("Macbeth");
        createScene("Hamlet Rehearsal");

        List<Scene> results = database.sceneDao().searchScenes("Hamlet");

        assertEquals(2, results.size());
        assertEquals("Hamlet", results.get(0).getName());
        assertEquals("Hamlet Rehearsal", results.get(1).getName());
    }

    @Test
    public void deletingSceneCascadesToSequencesAndCombatants() {
        int sceneId = createScene("Hamlet");

        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int combatantId = createCombatant(sceneId, "A", "Fighter A", 0);

        Scene scene =  database.sceneDao().getSceneById(sceneId);

        database.sceneDao().delete(scene);

        assertNull(database.sceneDao().getSceneById(sceneId));
        assertNull(database.sequenceDao().getSequenceById(sequenceId));
        assertNull(database.combatantDao().getCombatantById(combatantId));
    }
}