package com.example.choreoforge.export;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.ChoreoAction;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SceneExcelExporterTest extends BaseDaoTest {

    private SceneExportData createExportData(String sceneName) {
        int sceneId = createScene(sceneName);

        int combatantA = createCombatant(sceneId, "A", "Combatant A", 1);
        int combatantB = createCombatant(sceneId, "B", "Combatant B", 2);
        int sequenceId = createSequence(sceneId, "Opening Exchange", 1);
        int rowId = createRow(sequenceId, "1", 1);

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantA, combatantB,
                false, "Cut 1", null, "Attack", 1, "First attack"));

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantB, combatantA,
                false, "Parry 1", null, "Defense", 1, "Defensive response"));

        return new SceneExportManager(database).loadScene(sceneId);
    }

    private Map<String, String> generateWorkbook(SceneExportData data) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new SceneExcelExporter().exportToStream(data, output);
        Map<String, String> files = new HashMap<>();

        try (ZipInputStream zip = new ZipInputStream(
                new ByteArrayInputStream(output.toByteArray()))) {

            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {

                ByteArrayOutputStream contents = new ByteArrayOutputStream();

                byte[] buffer = new byte[1024];
                int length;

                while ((length = zip.read(buffer)) != -1) {
                    contents.write(buffer, 0, length);
                }

                files.put(entry.getName(), new String(contents.toByteArray(), "UTF-8"));

                zip.closeEntry();
            }
        }

        return files;
    }

    @Test
    public void export_createsValidWorkbookStructure() throws Exception {
        SceneExportData data = createExportData("Opening Duel");
        Map<String, String> files = generateWorkbook(data);

        assertTrue(files.containsKey("[Content_Types].xml"));
        assertTrue(files.containsKey("_rels/.rels"));
        assertTrue(files.containsKey("xl/workbook.xml"));
        assertTrue(files.containsKey("xl/styles.xml"));
        assertTrue(files.containsKey("xl/worksheets/sheet1.xml"));
        assertTrue(files.containsKey("xl/worksheets/sheet2.xml"));
    }

    @Test
    public void export_createsBothExpectedWorksheets() throws Exception {
        SceneExportData data = createExportData("Opening Duel");
        Map<String, String> files = generateWorkbook(data);
        String workbook = files.get("xl/workbook.xml");

        assertNotNull(workbook);

        assertTrue(workbook.contains("Scene Information"));
        assertTrue(workbook.contains("Choreography"));
    }

    @Test
    public void export_includesSceneAndCombatantInformation() throws Exception {

        SceneExportData data = createExportData("Opening Duel");

        Map<String, String> files = generateWorkbook(data);

        String sceneSheet = files.get("xl/worksheets/sheet1.xml");

        assertNotNull(sceneSheet);

        assertTrue(sceneSheet.contains("Opening Duel"));
        assertTrue(sceneSheet.contains("Number of Combatants"));
        assertTrue(sceneSheet.contains("Weapon Classification"));
        assertTrue(sceneSheet.contains("Combatant A"));
        assertTrue(sceneSheet.contains("Combatant B"));
    }

    @Test
    public void export_includesChoreographyAndActionNotes() throws Exception {
        SceneExportData data = createExportData("Opening Duel");
        Map<String, String> files = generateWorkbook(data);
        String choreographySheet = files.get("xl/worksheets/sheet2.xml");

        assertNotNull(choreographySheet);

        assertTrue(choreographySheet.contains("Opening Exchange"));
        assertTrue(choreographySheet.contains("Cut 1"));
        assertTrue(choreographySheet.contains("Parry 1"));
        assertTrue(choreographySheet.contains("First attack"));
        assertTrue(choreographySheet.contains("Defensive response"));
    }

    @Test
    public void export_escapesSpecialCharacters() throws Exception {
        SceneExportData data = createExportData("Duel & Defense <Act 1>");
        Map<String, String> files = generateWorkbook(data);
        String sceneSheet = files.get("xl/worksheets/sheet1.xml");

        assertNotNull(sceneSheet);

        assertTrue(sceneSheet.contains("&amp;"));
        assertTrue(sceneSheet.contains("&lt;"));
        assertTrue(sceneSheet.contains("&gt;"));
    }

    @Test
    public void export_generatesWellFormedXml() throws Exception {
        SceneExportData data = createExportData("Opening Duel");
        Map<String, String> files = generateWorkbook(data);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        for (Map.Entry<String, String> entry : files.entrySet()) {
            if (!entry.getKey().endsWith(".xml") && !entry.getKey().endsWith(".rels")) {
                continue;
            }

            factory.newDocumentBuilder().parse(new ByteArrayInputStream(entry.getValue().getBytes("UTF-8")));
        }
    }

    @Test
    public void export_handlesSceneWithoutCombatantsOrSequences() throws Exception {

        int sceneId = createScene("Empty Scene");

        SceneExportData data = new SceneExportManager(database).loadScene(sceneId);

        Map<String, String> files = generateWorkbook(data);

        assertNotNull(files.get("xl/worksheets/sheet1.xml"));
        assertNotNull(files.get("xl/worksheets/sheet2.xml"));
    }
}