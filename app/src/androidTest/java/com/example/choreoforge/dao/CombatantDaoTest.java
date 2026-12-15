package com.example.choreoforge.dao;

import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.database.Combatant;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class CombatantDaoTest extends BaseDaoTest {

    @Test
    public void insertAndRetrieveCombatant() {
        int sceneId = createScene("Hamlet");

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        Combatant result = database.combatantDao().getCombatantById(combatantId);

        assertNotNull(result);
        assertEquals("A", result.getLetter());
        assertEquals("Hamlet", result.getName());
        assertEquals("Rapier", result.getWeaponClassification());
        assertEquals(sceneId, result.getSceneId());
    }

    @Test
    public void retrieveCombatantsInPositionOrder() {
        int sceneId = createScene("Hamlet");

        createCombatant(sceneId, "C", "Combatant C", 2);
        createCombatant(sceneId, "A", "Combatant A", 0);
        createCombatant(sceneId, "B", "Combatant B", 1);

        List<Combatant> combatants = database.combatantDao().getCombatantsForScene(sceneId);

        assertEquals(3, combatants.size());
        assertEquals("A", combatants.get(0).getLetter());
        assertEquals("B", combatants.get(1).getLetter());
        assertEquals("C", combatants.get(2).getLetter());
    }

    @Test
    public void combatantsAreFilteredByScene() {
        int firstScene = createScene("Hamlet");
        int secondScene = createScene("Macbeth");

        createCombatant(firstScene, "A", "Hamlet", 0);
        createCombatant(secondScene, "B", "Macbeth", 0);

        List<Combatant> results = database.combatantDao().getCombatantsForScene(firstScene);

        assertEquals(1, results.size());
        assertEquals("Hamlet", results.get(0).getName());
    }

    @Test
    public void updateCombatant() {
        int sceneId = createScene("Hamlet");

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        Combatant combatant = database.combatantDao().getCombatantById(combatantId);

        combatant.setLetter("B");
        combatant.setName("Updated Hamlet");
        combatant.setWeaponClassification("Longsword");
        combatant.setPosition(3);

        database.combatantDao().update(combatant);

        Combatant updated = database.combatantDao().getCombatantById(combatantId);

        assertEquals("B", updated.getLetter());
        assertEquals("Updated Hamlet", updated.getName());
        assertEquals("Longsword", updated.getWeaponClassification());
        assertEquals(3, updated.getPosition());
    }

    @Test
    public void deleteCombatant() {
        int sceneId = createScene("Hamlet");

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        Combatant combatant = database.combatantDao().getCombatantById(combatantId);

        database.combatantDao().delete(combatant);

        assertNull(database.combatantDao().getCombatantById(combatantId));
    }

    @Test
    public void deletingSceneCascadesToCombatants() {
        int sceneId = createScene("Hamlet");

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        database.sceneDao().delete(database.sceneDao().getSceneById(sceneId));

        assertNull(database.combatantDao().getCombatantById(combatantId));
    }
}