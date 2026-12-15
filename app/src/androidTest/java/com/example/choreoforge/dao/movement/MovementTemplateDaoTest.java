package com.example.choreoforge.dao.movement;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MovementTemplateDaoTest extends BaseDaoTest {

    private MovementTemplate createTemplate(String name, String description, String category, boolean isCustom) {

        return new MovementTemplate(name, description, category, false,
                false, null, isCustom);
    }

    @Test
    public void insertAndRetrieveTemplate() {
        MovementTemplate template = createTemplate("Custom Cut",
                "A test cutting movement", "Attack", true);

        long id = database.movementTemplateDao().insert(template);

        MovementTemplate result = database.movementTemplateDao().getTemplateById((int) id);

        assertNotNull(result);
        assertEquals("Custom Cut", result.getName());
        assertEquals("A test cutting movement", result.getDescription());
        assertEquals("Attack", result.getCategory());
        assertTrue(result.isCustom());
    }

    @Test
    public void updateChangesTemplate() {
        MovementTemplate template = createTemplate("Original",
                "Original description", "Attack", true);

        template.setTemplateId((int) database.movementTemplateDao().insert(template));

        template.setName("Updated");
        template.setDescription("Updated description");
        template.setCategory("Defense");
        template.setRequiresEdgeCheck(true);
        template.setSupportsOffHand(true);
        template.setUsageNotes("Updated notes");

        database.movementTemplateDao().update(template);

        MovementTemplate result = database.movementTemplateDao().getTemplateById(template.getTemplateId());

        assertEquals("Updated", result.getName());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Defense", result.getCategory());
        assertTrue(result.isRequiresEdgeCheck());
        assertTrue(result.isSupportsOffHand());
        assertEquals("Updated notes", result.getUsageNotes());
    }

    @Test
    public void deleteRemovesTemplate() {
        MovementTemplate template = createTemplate("Temporary",
                "Temporary description", "Attack", true);

        template.setTemplateId((int) database.movementTemplateDao().insert(template));

        database.movementTemplateDao().delete(template);

        assertNull(database.movementTemplateDao().getTemplateById(template.getTemplateId()));
    }

    @Test
    public void getAllTemplatesSortsByCategoryAndName() {
        database.movementTemplateDao().insert(createTemplate("Cut 2",
                "Description", "Attack", false));

        database.movementTemplateDao().insert(createTemplate("Cut 1",
                "Description", "Attack", false));

        database.movementTemplateDao().insert(createTemplate("Parry 2",
                "Description", "Defense", false));

        database.movementTemplateDao().insert(createTemplate("Parry 1",
                "Description", "Defense", false));

        List<MovementTemplate> results = database.movementTemplateDao().getAllTemplates();

        assertEquals(4, results.size());

        assertEquals("Cut 1", results.get(0).getName());
        assertEquals("Cut 2", results.get(1).getName());
        assertEquals("Parry 1", results.get(2).getName());
        assertEquals("Parry 2", results.get(3).getName());
    }

    @Test
    public void getTemplatesByCategoryReturnsOnlyMatchingCategory() {
        database.movementTemplateDao().insert(createTemplate("Cut 1",
                "Description", "Attack", false));

        database.movementTemplateDao().insert(createTemplate("Parry 1",
                "Description", "Defense", false));

        database.movementTemplateDao().insert(createTemplate("Cut 2",
                "Description", "Attack", false));

        List<MovementTemplate> results = database.movementTemplateDao().getTemplatesByCategory("Attack");

        assertEquals(2, results.size());

        for (MovementTemplate template : results) {
            assertEquals("Attack", template.getCategory());
        }
    }

    @Test
    public void searchTemplatesFindsByName() {
        database.movementTemplateDao().insert(createTemplate("Cut 1",
                "Description", "Attack", false));

        database.movementTemplateDao().insert(createTemplate("Parry 1",
                "Description", "Defense", false));

        List<MovementTemplate> results = database.movementTemplateDao().searchTemplates("Cut");

        assertEquals(1, results.size());
        assertEquals("Cut 1", results.get(0).getName());
    }

    @Test
    public void searchTemplatesFindsByDescription() {
        database.movementTemplateDao().insert(createTemplate("Movement A",
                "Protective movement", "Defense", false));

        database.movementTemplateDao().insert(createTemplate("Movement B",
                "Offensive movement", "Attack", false));

        List<MovementTemplate> results = database.movementTemplateDao().searchTemplates("Protective");

        assertEquals(1, results.size());
        assertEquals("Movement A", results.get(0).getName());
    }

    @Test
    public void searchTemplatesFindsByCategory() {
        database.movementTemplateDao().insert(createTemplate("Movement A",
                "Description", "Footwork", false));

        database.movementTemplateDao().insert(createTemplate("Movement B",
                "Description", "Defense", false));

        List<MovementTemplate> results = database.movementTemplateDao().searchTemplates("Footwork");

        assertEquals(1, results.size());
        assertEquals("Movement A", results.get(0).getName());
    }

    @Test
    public void getCustomTemplatesReturnsOnlyCustomTemplates() {
        database.movementTemplateDao().insert(createTemplate("Standard Cut",
                "Description", "Attack", false));

        database.movementTemplateDao().insert(createTemplate("Custom Cut",
                "Description", "Attack", true));

        List<MovementTemplate> results = database.movementTemplateDao().getCustomTemplates();

        assertEquals(1, results.size());
        assertEquals("Custom Cut", results.get(0).getName());
        assertTrue(results.get(0).isCustom());
    }

    @Test
    public void getStandardTemplatesReturnsOnlyStandardTemplates() {
        database.movementTemplateDao().insert(createTemplate("Standard Cut",
                "Description", "Attack", false));

        database.movementTemplateDao().insert(createTemplate("Custom Cut",
                "Description", "Attack", true));

        List<MovementTemplate> results = database.movementTemplateDao().getStandardTemplates();

        assertEquals(1, results.size());
        assertEquals("Standard Cut", results.get(0).getName());
        assertFalse(results.get(0).isCustom());
    }

    @Test
    public void customAndStandardTemplatesRemainSeparate() {
        database.movementTemplateDao().insert(createTemplate("Standard Cut",
                "Description", "Attack", false));
        database.movementTemplateDao().insert(createTemplate("Custom Cut",
                "Description", "Attack", true));

        assertEquals(1, database.movementTemplateDao().getCustomTemplates().size());
        assertEquals(1, database.movementTemplateDao().getStandardTemplates().size());
        assertEquals(2, database.movementTemplateDao().getAllTemplates().size());
    }
}