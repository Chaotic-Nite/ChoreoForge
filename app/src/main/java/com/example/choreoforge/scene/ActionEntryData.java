package com.example.choreoforge.scene;

import com.example.choreoforge.database.Combatant;

import java.util.ArrayList;
import java.util.List;

public class ActionEntryData {

    public Combatant aggressor;
    public String actionName;
    public String aggressorNotes;
    public List<DefenderResponse> responses = new ArrayList<>();

    public static class DefenderResponse {
        public Combatant defender;
        public String responseName;
        public String notes;
        public Integer templateId;

        public DefenderResponse(Combatant defender, String responseName, String notes, Integer templateId) {
            this.defender = defender;
            this.responseName = responseName;
            this.notes = notes;
            this.templateId = templateId;
        }
    }
}