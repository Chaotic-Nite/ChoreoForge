package com.example.choreoforge.dao.movement;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.movement.Movement;
import com.example.choreoforge.database.movement.SequenceMovementConnection;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SequenceMovementConnectionDaoTest extends BaseDaoTest {

    private int createMovement(int sequenceId, String name, int position) {
        Movement movement = new Movement(sequenceId, null,  name,
                "Test description", "Attack", "Combatant A",
                "Rapier", position, false, null, null);

        return (int) database.movementDao().insert(movement);
    }

    @Test
    public void insertAndRetrieveConnection() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        int sourceId = createMovement(sequenceId, "Cut 1", 0);
        int responseId = createMovement(sequenceId, "Parry 1", 1);

        SequenceMovementConnection connection = new SequenceMovementConnection(sourceId, responseId, "Response");

        long connectionId = database.sequenceMovementConnectionDao().insert(connection);

        assertTrue(connectionId > 0);

        List<SequenceMovementConnection> results = database.sequenceMovementConnectionDao().getResponsesForMovement(sourceId);

        assertEquals(1, results.size());
        assertEquals(responseId, results.get(0).getResponseMovementId());
    }

    @Test
    public void getResponsesForMovementReturnsOnlyMatchingConnections() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        int sourceId = createMovement(sequenceId, "Cut 1", 0);
        int responseOne = createMovement(sequenceId, "Parry 1", 1);
        int responseTwo = createMovement(sequenceId, "Parry 7", 2);
        int unrelated = createMovement(sequenceId, "Cut 2", 3);

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(sourceId, responseOne, "Response"));

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(sourceId, responseTwo, "Response"));

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(unrelated, responseOne, "Response"));

        List<SequenceMovementConnection> results = database.sequenceMovementConnectionDao().getResponsesForMovement(sourceId);

        assertEquals(2, results.size());
    }

    @Test
    public void getSourcesForMovementReturnsMatchingConnections() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        int sourceOne = createMovement(sequenceId, "Cut 1", 0);
        int sourceTwo = createMovement(sequenceId, "Thrust 1", 1);
        int responseId = createMovement(sequenceId, "Parry 1", 2);

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(sourceOne, responseId, "Response"));

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(sourceTwo, responseId, "Response"));

        List<SequenceMovementConnection> results = database.sequenceMovementConnectionDao().getSourcesForMovement(responseId);

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(item -> item.getSourceMovementId() == sourceOne));
        assertTrue(results.stream().anyMatch(item -> item.getSourceMovementId() == sourceTwo));
    }

    @Test
    public void deleteRemovesConnection() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        int sourceId = createMovement(sequenceId, "Cut 1", 0);
        int responseId = createMovement(sequenceId, "Parry 1", 1);

        SequenceMovementConnection connection = new SequenceMovementConnection(sourceId, responseId, "Response");

        connection.setConnectionId((int) database.sequenceMovementConnectionDao().insert(connection));

        database.sequenceMovementConnectionDao().delete(connection);

        assertTrue(database.sequenceMovementConnectionDao().getResponsesForMovement(sourceId).isEmpty());
    }

    @Test
    public void deletingSourceMovementCascadesConnectionDeletion() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        int sourceId = createMovement(sequenceId, "Cut 1", 0);
        int responseId = createMovement(sequenceId, "Parry 1", 1);

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(sourceId, responseId, "Response"));

        Movement source = database.movementDao().getMovementById(sourceId);
        database.movementDao().delete(source);

        assertTrue(database.sequenceMovementConnectionDao().getSourcesForMovement(responseId).isEmpty());
    }

    @Test
    public void deletingResponseMovementCascadesConnectionDeletion() {
        int sceneId = createScene("Test Scene");
        int sequenceId = createSequence(sceneId, "Test Sequence", 0);

        int sourceId = createMovement(sequenceId, "Cut 1", 0);
        int responseId = createMovement(sequenceId, "Parry 1", 1);

        database.sequenceMovementConnectionDao().insert(new SequenceMovementConnection(sourceId, responseId, "Response"));

        Movement response = database.movementDao().getMovementById(responseId);
        database.movementDao().delete(response);

        assertTrue(database.sequenceMovementConnectionDao().getResponsesForMovement(sourceId).isEmpty());
    }
}