package com.example.choreoforge.export;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.ChoreoAction;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SceneExportManagerTest extends BaseDaoTest {

    @Test
    public void loadScene_returnsSceneInformation() {
        int sceneId = createScene("Opening Duel");

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        assertNotNull(data);
        assertEquals("Opening Duel", data.getScene().getName());
        assertEquals("Test scene", data.getScene().getDescription());
        assertEquals(2, data.getScene().getNumberOfFighters());
        assertEquals("Rapier", data.getScene().getWeaponClassification());
    }

    @Test
    public void loadScene_returnsCombatantsInPositionOrder() {
        int sceneId = createScene("Opening Duel");

        createCombatant(sceneId, "B", "Combatant B", 2);
        createCombatant(sceneId, "A", "Combatant A", 1);

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        assertEquals(2, data.getCombatants().size());
        assertEquals("Combatant A", data.getCombatants().get(0).getName());
        assertEquals("Combatant B", data.getCombatants().get(1).getName());
    }

    @Test
    public void loadScene_returnsSequencesInPositionOrder() {
        int sceneId = createScene("Opening Duel");

        createSequence(sceneId, "Second Sequence", 2);
        createSequence(sceneId, "First Sequence", 1);

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        assertEquals(2, data.getSequences().size());
        assertEquals("First Sequence", data.getSequences().get(0).getSequence().getName());
        assertEquals("Second Sequence", data.getSequences().get(1).getSequence().getName());
    }

    @Test
    public void loadScene_returnsRowsAndActions() {
        int sceneId = createScene("Opening Duel");

        int combatantA = createCombatant(sceneId, "A", "Combatant A", 1);
        int combatantB = createCombatant(sceneId, "B", "Combatant B", 2);

        int sequenceId = createSequence(sceneId, "Opening Exchange", 1);

        int rowId = createRow(sequenceId, "1", 1);

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantA, combatantB,
                false, "Cut 1", null, "Attack", 1, "First attack"));

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantB, combatantA,
                false, "Parry 1", null, "Defense", 1, "Defensive response"));

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        assertEquals(1, data.getSequences().size());

        SceneExportData.SequenceData sequenceData = data.getSequences().get(0);

        assertEquals(1, sequenceData.getRows().size());

        SceneExportData.RowData rowData = sequenceData.getRows().get(0);

        assertEquals("1", rowData.getRow().getCountLabel());
        assertEquals(2, rowData.getActions().size());
        assertEquals("Cut 1", rowData.getActions().get(0).getName());
        assertEquals("Parry 1", rowData.getActions().get(1).getName());
    }

    @Test
    public void loadScene_returnsActionsInCombatantOrder() {
        int sceneId = createScene("Opening Duel");

        int combatantB = createCombatant(sceneId, "B", "Combatant B", 2);
        int combatantA = createCombatant(sceneId, "A", "Combatant A", 1);

        int sequenceId = createSequence(sceneId, "Opening Exchange", 1);
        int rowId = createRow(sequenceId, "1", 1);

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantB, null,
                false, "Thrust", null, "Attack", 1, ""));

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantA, null,
                false, "Cut 1", null, "Attack", 1, ""));

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        SceneExportData.RowData rowData = data.getSequences().get(0).getRows().get(0);

        assertEquals(2, rowData.getActions().size());

        assertEquals("Cut 1", rowData.getActions().get(0).getName());
        assertEquals("Thrust", rowData.getActions().get(1).getName());
    }

    @Test
    public void loadScene_handlesSceneWithoutSequences() {
        int sceneId = createScene("Empty Scene");

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        assertNotNull(data);
        assertTrue(data.getSequences().isEmpty());
        assertTrue(data.getCombatants().isEmpty());
    }

    @Test
    public void loadScene_handlesSequenceWithoutRows() {
        int sceneId = createScene("Opening Duel");

        createSequence(sceneId, "Empty Sequence", 1);

        SceneExportManager manager = new SceneExportManager(database);
        SceneExportData data = manager.loadScene(sceneId);

        assertEquals(1, data.getSequences().size());
        assertTrue(data.getSequences().get(0).getRows().isEmpty());
    }

    @Test
    public void loadScene_throwsExceptionWhenSceneDoesNotExist() {
        SceneExportManager manager = new SceneExportManager(database);

        try {
            manager.loadScene(999);
            fail("Expected IllegalArgumentException for missing scene.");
        } catch (IllegalArgumentException exception) {
            assertEquals("The requested scene could not be found.", exception.getMessage());
        }
    }
}