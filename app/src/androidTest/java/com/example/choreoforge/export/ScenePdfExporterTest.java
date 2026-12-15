package com.example.choreoforge.export;

import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.choreoforge.dao.BaseDaoTest;
import com.example.choreoforge.database.ChoreoAction;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ScenePdfExporterTest extends BaseDaoTest {

    private SceneExportData createExportData(String sceneName) {
        int sceneId = createScene(sceneName);

        int combatantA = createCombatant(sceneId, "A", "Combatant A", 1);
        int combatantB = createCombatant(sceneId, "B", "Combatant B", 2);
        int sequenceId = createSequence(sceneId, "Opening Exchange", 1);
        int rowId = createRow(sequenceId, "1", 1);

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantA, combatantB,
                false, "Cut 1", null,"Attack",1,
                "First attack")
        );

        database.choreoActionDao().insert(new ChoreoAction(rowId, combatantB, combatantA,
                false, "Parry 1", null, "Defense", 1,
                "Defensive response"));

        return new SceneExportManager(database).loadScene(sceneId);
    }

    private File generatePdf(SceneExportData data) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        new ScenePdfExporter().exportToStream(data, output);

        File file = new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),
                "export-test.pdf");

        try (FileOutputStream fileOutput = new FileOutputStream(file)) {
            fileOutput.write(output.toByteArray());
        }

        return file;
    }

    @Test
    public void export_createsNonemptyPdf() throws Exception {
        SceneExportData data = createExportData("Opening Duel");

        File file = generatePdf(data);

        assertTrue(file.exists());
        assertTrue(file.length() > 0);

        assertTrue(file.delete());
    }

    @Test
    public void export_createsReadablePdf() throws Exception {
        SceneExportData data = createExportData("Opening Duel");

        File file = generatePdf(data);

        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
             PdfRenderer renderer = new PdfRenderer(descriptor)) {

            assertTrue(renderer.getPageCount() >= 2);
        }

        assertTrue(file.delete());
    }

    @Test
    public void export_createsAdditionalPagesForLongScenes() throws Exception {

        int sceneId = createScene("Extended Duel");
        int combatantA = createCombatant(sceneId, "A", "Combatant A", 1);
        int combatantB = createCombatant(sceneId, "B", "Combatant B", 2);
        int sequenceId = createSequence(sceneId, "Extended Exchange", 1);

        for (int i = 1; i <= 60; i++) {

            int rowId = createRow(sequenceId, String.valueOf(i), i);

            database.choreoActionDao().insert(new ChoreoAction(rowId, combatantA, combatantB,
                    false, "Cut 1", null, "Attack", 1,
                    "A detailed choreography note for count " + i)
            );

            database.choreoActionDao().insert(new ChoreoAction(rowId, combatantB, combatantA,
                    false, "Parry 1", null, "Defense", 1,
                    "A defensive response for count " + i));
        }

        SceneExportData data = new SceneExportManager(database).loadScene(sceneId);

        File file = generatePdf(data);

        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
             PdfRenderer renderer = new PdfRenderer(descriptor)) {

            assertTrue("Long choreography should produce multiple pages.", renderer.getPageCount() > 2);
        }

        assertTrue(file.delete());
    }

    @Test
    public void export_handlesSceneWithoutSequences() throws Exception {
        int sceneId = createScene("Empty Scene");

        SceneExportData data = new SceneExportManager(database).loadScene(sceneId);

        File file = generatePdf(data);

        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
             PdfRenderer renderer = new PdfRenderer(descriptor)) {
            assertEquals(1, renderer.getPageCount());
        }

        assertTrue(file.delete());
    }
}