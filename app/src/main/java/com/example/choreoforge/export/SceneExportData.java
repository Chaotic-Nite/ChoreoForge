package com.example.choreoforge.export;

import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.ChoreoRow;
import com.example.choreoforge.database.ChoreoAction;

import java.util.List;

public class SceneExportData {

    private final Scene scene;
    private final List<Combatant> combatants;
    private final List<SequenceData> sequences;

    public SceneExportData(Scene scene, List<Combatant> combatants, List<SequenceData> sequences) {
        this.scene = scene;
        this.combatants = combatants;
        this.sequences = sequences;
    }

    public Scene getScene() {
        return scene;
    }

    public List<Combatant> getCombatants() {
        return combatants;
    }

    public List<SequenceData> getSequences() {
        return sequences;
    }

    public static class SequenceData {
        private final Sequence sequence;
        private final List<RowData> rows;

        public SequenceData(Sequence sequence, List<RowData> rows) {
            this.sequence = sequence;
            this.rows = rows;
        }

        public Sequence getSequence() {
            return sequence;
        }

        public List<RowData> getRows() {
            return rows;
        }
    }

    public static class RowData {
        private final ChoreoRow row;
        private final List<ChoreoAction> actions;

        public RowData(ChoreoRow row, List<ChoreoAction> actions) {
            this.row = row;
            this.actions = actions;
        }

        public ChoreoRow getRow() {
            return row;
        }

        public List<ChoreoAction> getActions() {
            return actions;
        }
    }
}