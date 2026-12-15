package com.example.choreoforge.dao.movement;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.movement.Movement;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MovementDaoTest extends BaseDaoTest {

    private Movement createMovement(int sequenceId, String name, String description, String category, int position) {

        return new Movement(sequenceId, null, name, description, category, "Combatant A",
                "Rapier", position, false, null, null);
    }

    @Test
    public void insertAndRetrieveMovement() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        Movement movement = createMovement(sequenceId, "Cut 1",
                "A cutting attack", "Attack", 0);

        long id = database.movementDao().insert(movement);

        Movement result = database.movementDao().getMovementById((int) id);

        assertNotNull(result);
        assertEquals("Cut 1", result.getName());
        assertEquals("A cutting attack", result.getDescription());
        assertEquals("Attack", result.getCategory());
        assertEquals(sequenceId, result.getSequenceId());
    }

    @Test
    public void updateChangesMovement() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        Movement movement = createMovement(sequenceId, "Original",
                "Original description", "Attack", 0);

        movement.setMovementId((int) database.movementDao().insert(movement));

        movement.setName("Updated");
        movement.setDescription("Updated description");
        movement.setCategory("Defense");
        movement.setPerformers("Combatant B");
        movement.setWeaponsProps("Longsword");
        movement.setPosition(2);
        movement.setUsesOffHand(true);
        movement.setOffHandAction("Secondary action");
        movement.setOffHandNotes("Additional notes");

        database.movementDao().update(movement);

        Movement result = database.movementDao().getMovementById(movement.getMovementId());

        assertEquals("Updated", result.getName());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Defense", result.getCategory());
        assertEquals("Combatant B", result.getPerformers());
        assertEquals("Longsword", result.getWeaponsProps());
        assertEquals(2, result.getPosition());
        assertTrue(result.isUsesOffHand());
        assertEquals("Secondary action", result.getOffHandAction());
        assertEquals("Additional notes", result.getOffHandNotes());
    }

    @Test
    public void deleteRemovesMovement() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        Movement movement = createMovement(sequenceId, "Temporary",
                "Description", "Attack", 0);

        movement.setMovementId((int) database.movementDao().insert(movement));

        database.movementDao().delete(movement);

        assertNull(database.movementDao().getMovementById(movement.getMovementId()));
    }

    @Test
    public void getMovementsForSequenceSortsByPosition() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "Third",
                "Description", "Attack", 2));

        database.movementDao().insert(createMovement(sequenceId, "First",
                "Description", "Attack", 0));

        database.movementDao().insert(createMovement(sequenceId, "Second",
                "Description", "Attack", 1));

        List<Movement> results = database.movementDao().getMovementsForSequence(sequenceId);

        assertEquals(3, results.size());
        assertEquals("First", results.get(0).getName());
        assertEquals("Second", results.get(1).getName());
        assertEquals("Third", results.get(2).getName());
    }

    @Test
    public void getMovementsForSequenceDoesNotReturnOtherSequences() {
        int sceneId = createScene("Test Scene");
        int firstSequence = createSequence(sceneId, "First Sequence", 0);
        int secondSequence = createSequence(sceneId, "Second Sequence", 1);

        database.movementDao().insert(createMovement(firstSequence, "Cut 1",
                "Description", "Attack", 0));

        database.movementDao().insert(createMovement(secondSequence, "Parry 1",
                "Description", "Defense", 0));

        List<Movement> results = database.movementDao().getMovementsForSequence(firstSequence);

        assertEquals(1, results.size());
        assertEquals("Cut 1", results.get(0).getName());
    }

    @Test
    public void searchMovementsFindsByName() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "Cut 1",
                "Description", "Attack", 0));

        database.movementDao().insert(createMovement(sequenceId, "Parry 1",
                "Description", "Defense", 1));

        List<Movement> results = database.movementDao().searchMovements("Cut");

        assertEquals(1, results.size());
        assertEquals("Cut 1", results.get(0).getName());
    }

    @Test
    public void searchMovementsFindsByDescription() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "Movement A",
                "Protective action", "Defense", 0));

        database.movementDao().insert(createMovement(sequenceId, "Movement B",
                "Offensive action", "Attack", 1));

        List<Movement> results = database.movementDao().searchMovements("Protective");

        assertEquals(1, results.size());
        assertEquals("Movement A", results.get(0).getName());
    }

    @Test
    public void searchMovementsFindsByCategory() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "Movement A",
                "Description", "Footwork", 0));

        database.movementDao().insert(createMovement(sequenceId, "Movement B",
                "Description", "Defense", 1));

        List<Movement> results = database.movementDao().searchMovements("Footwork");

        assertEquals(1, results.size());
        assertEquals("Movement A", results.get(0).getName());
    }

    @Test
    public void searchMovementsSortsByPosition() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "Cut 2",
                "Cutting attack", "Attack", 2));

        database.movementDao().insert(createMovement(sequenceId, "Cut 1",
                "Cutting attack", "Attack", 0));

        database.movementDao().insert(createMovement(sequenceId, "Cut 3",
                "Cutting attack", "Attack", 1));

        List<Movement> results = database.movementDao().searchMovements("Cut");

        assertEquals(3, results.size());
        assertEquals("Cut 1", results.get(0).getName());
        assertEquals("Cut 3", results.get(1).getName());
        assertEquals("Cut 2", results.get(2).getName());
    }

    @Test
    public void getLastPositionReturnsHighestPosition() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "First",
                "Description", "Attack", 0));

        database.movementDao().insert(createMovement(sequenceId, "Third",
                "Description", "Attack", 2));

        database.movementDao().insert(createMovement(sequenceId, "Second",
                "Description", "Attack", 1));

        assertEquals(Integer.valueOf(2), database.movementDao().getLastPosition(sequenceId));
    }

    @Test
    public void getLastPositionReturnsNullWhenSequenceIsEmpty() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Empty Sequence", 0);

        assertNull(database.movementDao().getLastPosition(sequenceId));
    }

    @Test
    public void deletingSequenceCascadesMovementDeletion() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        database.movementDao().insert(createMovement(sequenceId, "Cut 1", "Description", "Attack", 0));
        database.sequenceDao().delete(database.sequenceDao().getSequenceById(sequenceId));

        assertTrue(database.movementDao().getMovementsForSequence(sequenceId).isEmpty());
    }
}