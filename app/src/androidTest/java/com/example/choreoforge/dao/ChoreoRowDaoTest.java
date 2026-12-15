package com.example.choreoforge.dao;

import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.database.ChoreoRow;
import com.example.choreoforge.database.Sequence;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ChoreoRowDaoTest extends BaseDaoTest {

    @Test
    public void insertAndRetrieveRow() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int rowId = createRow(sequenceId, "1", 0);

        ChoreoRow result = database.choreoRowDao().getRowById(rowId);

        assertNotNull(result);
        assertEquals(sequenceId, result.getSequenceId());
        assertEquals("1", result.getCountLabel());
        assertEquals(0, result.getPosition());
        assertFalse(result.isSimultaneous());
    }

    @Test
    public void retrieveRowsInPositionOrder() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        createRow(sequenceId, "3", 2);
        createRow(sequenceId, "1", 0);
        createRow(sequenceId, "2", 1);

        List<ChoreoRow> rows = database.choreoRowDao().getRowsForSequence(sequenceId);

        assertEquals(3, rows.size());
        assertEquals("1", rows.get(0).getCountLabel());
        assertEquals("2", rows.get(1).getCountLabel());
        assertEquals("3", rows.get(2).getCountLabel());
    }

    @Test
    public void updateRow() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int rowId = createRow(sequenceId, "1", 0);

        ChoreoRow row = database.choreoRowDao().getRowById(rowId);

        row.setCountLabel("2");
        row.setPosition(1);
        row.setSimultaneous(true);

        database.choreoRowDao().update(row);

        ChoreoRow updated = database.choreoRowDao().getRowById(rowId);

        assertEquals("2", updated.getCountLabel());
        assertEquals(1, updated.getPosition());
        assertTrue(updated.isSimultaneous());
    }

    @Test
    public void deleteRow() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int rowId = createRow(sequenceId, "1", 0);

        ChoreoRow row = database.choreoRowDao().getRowById(rowId);

        database.choreoRowDao().delete(row);

        assertNull(database.choreoRowDao().getRowById(rowId));
    }

    @Test
    public void getLastPositionReturnsHighestPosition() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        createRow(sequenceId, "1", 0);
        createRow(sequenceId, "2", 1);
        createRow(sequenceId, "3", 2);

        Integer lastPosition = database.choreoRowDao().getLastPosition(sequenceId);

        assertNotNull(lastPosition);
        assertEquals(Integer.valueOf(2), lastPosition);
    }

    @Test
    public void getLastPositionReturnsNullWhenNoRowsExist() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        Integer lastPosition = database.choreoRowDao().getLastPosition(sequenceId);

        assertNull(lastPosition);
    }

    @Test
    public void rowsAreFilteredBySequence() {
        int sceneId = createScene("Hamlet");

        int firstSequence = createSequence(sceneId, "Opening Fight", 0);
        int secondSequence = createSequence(sceneId, "Final Fight", 1);

        createRow(firstSequence, "1", 0);
        createRow(firstSequence, "2", 1);
        createRow(secondSequence, "1", 0);

        List<ChoreoRow> rows = database.choreoRowDao().getRowsForSequence(firstSequence);

        assertEquals(2, rows.size());
    }

    @Test
    public void deletingSequenceCascadesToRows() {
        int sceneId = createScene("Hamlet");
        int sequenceId = createSequence(sceneId, "Opening Fight", 0);

        int rowId = createRow(sequenceId, "1", 0);

        Sequence sequence = database.sequenceDao().getSequenceById(sequenceId);

        database.sequenceDao().delete(sequence);

        assertNull(database.choreoRowDao().getRowById(rowId));
    }
}