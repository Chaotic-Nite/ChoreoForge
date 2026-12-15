package com.example.choreoforge.dao;

import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.database.ChoreoAction;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ChoreoActionDaoTest extends BaseDaoTest {

    private int createAction(int rowId, int combatantId, Integer targetCombatantId, String name, int position) {
        ChoreoAction action = new ChoreoAction(
                rowId,
                combatantId,
                targetCombatantId,
                false,
                name,
                null,
                "Attack",
                position,
                "Test notes"
        );

        return (int) database.choreoActionDao().insert(action);
    }

    @Test
    public void insertAndRetrieveAction() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);
        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        int actionId = createAction(rowId, combatantId, null, "Cut 1", 0);

        ChoreoAction result = database.choreoActionDao().getActionById(actionId);

        assertNotNull(result);
        assertEquals("Cut 1", result.getName());
        assertEquals(combatantId, result.getCombatantId());
        assertEquals(rowId, result.getRowId());
        assertEquals("Attack", result.getActionType());
        assertEquals("Test notes", result.getNotes());
    }

    @Test
    public void updateAction() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);
        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        int actionId = createAction(rowId, combatantId, null, "Cut 1", 0);

        ChoreoAction action = database.choreoActionDao().getActionById(actionId);

        action.setName("Parry 1");
        action.setActionType("Defense");
        action.setPosition(1);
        action.setNotes("Updated notes");
        action.setTargetsAll(true);

        database.choreoActionDao().update(action);

        ChoreoAction updated = database.choreoActionDao().getActionById(actionId);

        assertEquals("Parry 1", updated.getName());
        assertEquals("Defense", updated.getActionType());
        assertEquals(1, updated.getPosition());
        assertEquals("Updated notes", updated.getNotes());
        assertTrue(updated.isTargetsAll());
    }

    @Test
    public void deleteAction() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);
        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        int actionId = createAction(rowId, combatantId, null, "Cut 1", 0);

        ChoreoAction action = database.choreoActionDao().getActionById(actionId);

        database.choreoActionDao().delete(action);

        assertNull(database.choreoActionDao().getActionById(actionId));
    }

    @Test
    public void retrieveActionsForRowInCombatantAndActionOrder() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);

        int combatantA = createCombatant(sceneId, "A", "Combatant A", 1);
        int combatantB = createCombatant(sceneId, "B", "Combatant B", 0);

        createAction(rowId, combatantA, null, "A First", 0);
        createAction(rowId, combatantA, null, "A Second", 1);
        createAction(rowId, combatantB, null, "B First", 0);

        List<ChoreoAction> actions = database.choreoActionDao().getActionsForRow(rowId);

        assertEquals(3, actions.size());

        assertEquals("B First", actions.get(0).getName());
        assertEquals("A First", actions.get(1).getName());
        assertEquals("A Second", actions.get(2).getName());
    }

    @Test
    public void retrieveActionsForCombatantInPositionOrder() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        createAction(rowId, combatantId, null, "Third", 2);
        createAction(rowId, combatantId, null, "First", 0);
        createAction(rowId, combatantId, null, "Second", 1);

        List<ChoreoAction> actions = database.choreoActionDao().getActionsForCombatant(combatantId);

        assertEquals(3, actions.size());
        assertEquals("First", actions.get(0).getName());
        assertEquals("Second", actions.get(1).getName());
        assertEquals("Third", actions.get(2).getName());
    }

    @Test
    public void countActionsIncludesActorAndTarget() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);

        int combatantA = createCombatant(sceneId, "A", "Combatant A", 0);
        int combatantB = createCombatant(sceneId, "B", "Combatant B", 1);
        int combatantC = createCombatant(sceneId, "C", "Combatant C", 2);

        createAction(rowId, combatantA, combatantB, "Cut 1", 0);
        createAction(rowId, combatantB, combatantA, "Parry 1", 1);
        createAction(rowId, combatantC, null, "Evade", 2);

        int count = database.choreoActionDao().countActionsForCombatantInScene(combatantA, sceneId);

        assertEquals(2, count);
    }

    @Test
    public void countActionsOnlyIncludesSpecifiedScene() {
        int firstScene = createScene("Hamlet");
        int secondScene = createScene("Macbeth");

        int firstSequence = createSequence(firstScene, "Opening Fight", 0);
        int secondSequence = createSequence(secondScene, "Final Fight", 0);

        int firstRow = createRow(firstSequence, "1", 0);
        int secondRow = createRow(secondSequence, "1", 0);

        int firstCombatant = createCombatant(firstScene, "A", "Hamlet", 0);
        int secondCombatant = createCombatant(secondScene, "B", "Macbeth", 0);

        createAction(firstRow, firstCombatant, null, "Cut 1", 0);
        createAction(secondRow, secondCombatant, null, "Cut 2", 0);

        int count = database.choreoActionDao().countActionsForCombatantInScene(secondCombatant, secondScene);

        assertEquals(1, count);
    }

    @Test
    public void deleteActionsForRow() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int firstRow = createRow(sequenceId, "1", 0);
        int secondRow = createRow(sequenceId, "2", 1);

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        createAction(firstRow, combatantId, null, "Cut 1", 0);
        createAction(firstRow, combatantId, null, "Cut 2", 1);
        createAction(secondRow, combatantId, null, "Cut 3", 0);

        database.choreoActionDao().deleteActionsForRow(firstRow);

        assertEquals(0, database.choreoActionDao().getActionsForRow(firstRow).size());

        assertEquals(1, database.choreoActionDao().getActionsForRow(secondRow).size());
    }

    @Test
    public void deletingTargetCombatantSetsTargetToNull() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);

        int attackerId = createCombatant(sceneId, "A", "Attacker", 0);
        int targetId = createCombatant(sceneId, "B", "Target", 1);

        int actionId = createAction(rowId, attackerId, targetId, "Cut 1", 0);

        database.combatantDao().delete(database.combatantDao().getCombatantById(targetId));

        ChoreoAction result = database.choreoActionDao().getActionById(actionId);

        assertNotNull(result);
        assertNull(result.getTargetCombatantId());
    }

    @Test
    public void deletingActingCombatantCascadesToActions() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);
        int rowId = createRow(sequenceId, "1", 0);

        int combatantId = createCombatant(sceneId, "A", "Hamlet", 0);

        int actionId = createAction(rowId, combatantId, null, "Cut 1", 0);

        database.combatantDao().delete(database.combatantDao().getCombatantById(combatantId));

        assertNull(database.choreoActionDao().getActionById(actionId));
    }
}