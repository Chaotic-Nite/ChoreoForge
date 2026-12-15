package com.example.choreoforge.dao.movement;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.movement.MovementConnection;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MovementConnectionDaoTest extends BaseDaoTest {

    private int createTemplate(String name) {
        MovementTemplate template = new MovementTemplate(name, "Test description", "Attack",
                false, false, null, false);

        return (int) database.movementTemplateDao().insert(template);
    }

    @Test
    public void insertAndRetrieveConnection() {
        int sourceId = createTemplate("Cut 1");
        int responseId = createTemplate("Parry 1");

        MovementConnection connection = new MovementConnection(sourceId, responseId, "Response");

        long id = database.movementConnectionDao().insert(connection);

        assertTrue(id > 0);

        List<MovementConnection> results = database.movementConnectionDao().getConnectionsForTemplate(sourceId);

        assertEquals(1, results.size());
        assertEquals(responseId, results.get(0).getResponseTemplateId());
    }

    @Test
    public void getConnectionsForTemplateReturnsOnlyMatchingSource() {
        int sourceOne = createTemplate("Cut 1");
        int sourceTwo = createTemplate("Cut 2");
        int response = createTemplate("Parry 1");

        database.movementConnectionDao().insert(new MovementConnection(sourceOne, response, "Response"));
        database.movementConnectionDao().insert(new MovementConnection(sourceTwo, response, "Response"));

        List<MovementConnection> results = database.movementConnectionDao().getConnectionsForTemplate(sourceOne);

        assertEquals(1, results.size());
        assertEquals(sourceOne, results.get(0).getSourceTemplateId());
    }

    @Test
    public void getConnectionsByTypeReturnsOnlyMatchingType() {
        int sourceId = createTemplate("Cut 1");
        int responseId = createTemplate("Parry 1");
        int otherId = createTemplate("Riposte");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, responseId, "Response"));
        database.movementConnectionDao().insert(new MovementConnection(sourceId, otherId, "Follow-up"));

        List<MovementConnection> results = database.movementConnectionDao().getConnectionsByType(sourceId, "Response");

        assertEquals(1, results.size());
        assertEquals("Response", results.get(0).getConnectionType());
        assertEquals(responseId, results.get(0).getResponseTemplateId());
    }

    @Test
    public void deleteRemovesConnection() {
        int sourceId = createTemplate("Cut 1");
        int responseId = createTemplate("Parry 1");

        MovementConnection connection = new MovementConnection(sourceId, responseId, "Response");

        connection.setConnectionId((int) database.movementConnectionDao().insert(connection));

        database.movementConnectionDao().delete(connection);

        assertTrue(database.movementConnectionDao().getConnectionsForTemplate(sourceId).isEmpty());
    }

    @Test
    public void deleteResponsesForTemplateRemovesOnlyResponseConnections() {
        int sourceId = createTemplate("Cut 1");
        int responseId = createTemplate("Parry 1");
        int followUpId = createTemplate("Riposte");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, responseId, "Response"));
        database.movementConnectionDao().insert(new MovementConnection(sourceId, followUpId, "Follow-up"));
        database.movementConnectionDao().deleteResponsesForTemplate(sourceId);

        List<MovementConnection> results = database.movementConnectionDao().getConnectionsForTemplate(sourceId);

        assertEquals(1, results.size());
        assertEquals("Follow-up", results.get(0).getConnectionType());
    }

    @Test
    public void replaceResponsesForTemplateReplacesExistingResponses() {
        int sourceId = createTemplate("Cut 1");
        int oldResponse = createTemplate("Parry 1");
        int newResponseOne = createTemplate("Parry 2");
        int newResponseTwo = createTemplate("Parry 3");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, oldResponse, "Response"));
        database.movementConnectionDao().replaceResponsesForTemplate(sourceId, Arrays.asList(newResponseOne, newResponseTwo));

        List<MovementConnection> results = database.movementConnectionDao().getConnectionsByType(sourceId, "Response");

        assertEquals(2, results.size());

        assertTrue(results.stream().anyMatch(connection ->
                connection.getResponseTemplateId() == newResponseOne));

        assertTrue(results.stream().anyMatch(connection ->
                connection.getResponseTemplateId() == newResponseTwo));

        assertFalse(results.stream().anyMatch(connection ->
                connection.getResponseTemplateId() == oldResponse));
    }

    @Test
    public void replaceResponsesForTemplateWithEmptyListRemovesAllResponses() {
        int sourceId = createTemplate("Cut 1");
        int responseOne = createTemplate("Parry 1");
        int responseTwo = createTemplate("Parry 2");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, responseOne, "Response"));
        database.movementConnectionDao().insert(new MovementConnection(sourceId, responseTwo, "Response"));
        database.movementConnectionDao().replaceResponsesForTemplate(sourceId, Collections.emptyList());

        assertTrue(database.movementConnectionDao().getConnectionsByType(sourceId, "Response").isEmpty());
    }

    @Test
    public void replaceResponsesPreservesOtherConnectionTypes() {
        int sourceId = createTemplate("Cut 1");
        int oldResponse = createTemplate("Parry 1");
        int newResponse = createTemplate("Parry 2");
        int followUp = createTemplate("Riposte");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, oldResponse, "Response"));
        database.movementConnectionDao().insert(new MovementConnection(sourceId, followUp, "Follow-up"));
        database.movementConnectionDao().replaceResponsesForTemplate(sourceId, Collections.singletonList(newResponse));

        List<MovementConnection> results = database.movementConnectionDao().getConnectionsForTemplate(sourceId);

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(connection ->
                "Response".equals(connection.getConnectionType()) && connection.getResponseTemplateId() == newResponse));

        assertTrue(results.stream().anyMatch(connection ->
                "Follow-up".equals(connection.getConnectionType()) && connection.getResponseTemplateId() == followUp));
    }

    @Test
    public void deletingSourceTemplateCascadesConnectionDeletion() {
        int sourceId = createTemplate("Cut 1");
        int responseId = createTemplate("Parry 1");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, responseId, "Response"));

        MovementTemplate source = database.movementTemplateDao().getTemplateById(sourceId);

        database.movementTemplateDao().delete(source);

        assertTrue(database.movementConnectionDao().getConnectionsForTemplate(sourceId).isEmpty());
    }

    @Test
    public void deletingResponseTemplateCascadesConnectionDeletion() {
        int sourceId = createTemplate("Cut 1");
        int responseId = createTemplate("Parry 1");

        database.movementConnectionDao().insert(new MovementConnection(sourceId, responseId, "Response"));

        MovementTemplate response = database.movementTemplateDao().getTemplateById(responseId);

        database.movementTemplateDao().delete(response);

        assertTrue(database.movementConnectionDao().getConnectionsForTemplate(sourceId).isEmpty());
    }
}