package com.example.choreoforge.dao;

import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.database.Sequence;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SequenceDaoTest extends BaseDaoTest {

    @Test
    public void insertAndRetrieveSequence() {
        int sceneId = createScene("Hamlet");

        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        Sequence result = database.sequenceDao().getSequenceById(sequenceId);

        assertNotNull(result);
        assertEquals("Opening Fight", result.getName());
        assertEquals(sceneId, result.getSceneId());
        assertEquals(0, result.getPosition());
    }

    @Test
    public void newSequenceDefaultsToContinuingCount() {
        int sceneId = createScene("Hamlet");

        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        Sequence result = database.sequenceDao().getSequenceById(sequenceId);

        assertTrue(result.isContinueCountFromPrevious());
    }

    @Test
    public void retrieveSequencesForSceneInPositionOrder() {
        int sceneId = createScene("Hamlet");

        createSequence(sceneId, "Final Fight", 2);
        createSequence(sceneId, "Opening Fight", 0);
        createSequence(sceneId, "Middle Fight", 1);

        List<Sequence> sequences = database.sequenceDao().getSequencesForScene(sceneId);

        assertEquals(3, sequences.size());
        assertEquals("Opening Fight", sequences.get(0).getName());
        assertEquals("Middle Fight", sequences.get(1).getName());
        assertEquals("Final Fight", sequences.get(2).getName());
    }

    @Test
    public void sequencesAreFilteredByScene() {
        int firstScene = createScene("Hamlet");
        int secondScene = createScene("Macbeth");

        createSequence(firstScene, "Opening Fight", 0);
        createSequence(secondScene, "Final Fight", 0);

        List<Sequence> results = database.sequenceDao().getSequencesForScene(firstScene);

        assertEquals(1, results.size());
        assertEquals("Opening Fight", results.get(0).getName());
    }

    @Test
    public void updateSequence() {
        int sceneId = createScene("Hamlet");

        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

        sequence.setName("Revised Opening Fight");
        sequence.setDescription("Updated sequence");
        sequence.setPosition(2);
        sequence.setContinueCountFromPrevious(false);

        database.sequenceDao().update(sequence);

        Sequence updated = database.sequenceDao().getSequenceById(sequenceId);

        assertEquals("Revised Opening Fight", updated.getName());
        assertEquals("Updated sequence", updated.getDescription());
        assertEquals(2, updated.getPosition());
        assertFalse(updated.isContinueCountFromPrevious());
    }

    @Test
    public void deleteSequence() {
        int sceneId = createScene("Hamlet");

        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

        database.sequenceDao().delete(sequence);

        assertNull(database.sequenceDao().getSequenceById(sequenceId));
    }

    @Test
    public void searchSequencesByName() {
        int sceneId = createScene("Hamlet");

        createSequence(sceneId, "Opening Fight", 0);
        createSequence(sceneId, "Final Fight", 1);
        createSequence(sceneId, "Opening Rehearsal", 2);

        List<Sequence> results = database.sequenceDao().searchSequences("Opening");

        assertEquals(2, results.size());
        assertEquals("Opening Fight", results.get(0).getName());
        assertEquals("Opening Rehearsal", results.get(1).getName());
    }

    @Test
    public void deletingSequenceCascadesToChoreoRows() {
        int sceneId = createScene("Hamlet");

        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int rowId = createRow(sequenceId, "1", 0);

        Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

        database.sequenceDao().delete(sequence);

        assertNull(database.sequenceDao().getSequenceById(sequenceId));
        assertNull(database.choreoRowDao().getRowById(rowId));
    }
}