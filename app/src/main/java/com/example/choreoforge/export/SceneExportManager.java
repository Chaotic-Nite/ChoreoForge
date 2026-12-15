package com.example.choreoforge.export;

import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.ChoreoAction;
import com.example.choreoforge.database.ChoreoRow;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;

import java.util.ArrayList;
import java.util.List;

public class SceneExportManager {
    private final ChoreoForgeDatabase database;

    public SceneExportManager(ChoreoForgeDatabase database) {
        this.database = database;
    }

    public SceneExportData loadScene(int sceneId) {
        Scene scene = database.sceneDao().getSceneById(sceneId);

        if (scene == null) {
            throw new IllegalArgumentException("The requested scene could not be found.");
        }

        List<Combatant> combatants = database.combatantDao().getCombatantsForScene(sceneId);
        List<Sequence> sequences = database.sequenceDao().getSequencesForScene(sceneId);
        List<SceneExportData.SequenceData> sequenceDataList = new ArrayList<>();

        for (Sequence sequence : sequences) {
            List<ChoreoRow> rows = database.choreoRowDao().getRowsForSequence(sequence.getSequenceId());

            List<SceneExportData.RowData> rowDataList = new ArrayList<>();

            for (ChoreoRow row : rows) {
                List<ChoreoAction> actions = database.choreoActionDao().getActionsForRow(row.getRowId());

                rowDataList.add(new SceneExportData.RowData(row, actions));
            }

            sequenceDataList.add(new SceneExportData.SequenceData(sequence, rowDataList));
        }

        return new SceneExportData(
                scene,
                combatants,
                sequenceDataList
        );
    }
}