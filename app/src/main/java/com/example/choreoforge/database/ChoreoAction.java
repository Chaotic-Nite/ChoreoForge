package com.example.choreoforge.database;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "choreo_actions",
        foreignKeys = {
                @ForeignKey(
                        entity = ChoreoRow.class,
                        parentColumns = "rowId",
                        childColumns = "rowId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Combatant.class,
                        parentColumns = "combatantId",
                        childColumns = "combatantId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Combatant.class,
                        parentColumns = "combatantId",
                        childColumns = "targetCombatantId",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index("rowId"),
                @Index("combatantId"),
                @Index("targetCombatantId")
        }
)
public class ChoreoAction {

    @PrimaryKey(autoGenerate = true)
    private int actionId;

    private int rowId;
    private int combatantId;
    private Integer targetCombatantId;

    private boolean targetsAll;
    private String name;
    private Integer templateId;

    private String actionType;
    private int position;
    private String notes;

    public ChoreoAction( int rowId, int combatantId, Integer targetCombatantId, boolean targetsAll,
            String name, Integer templateId, String actionType, int position, String notes ) {
        this.rowId = rowId;
        this.combatantId = combatantId;
        this.targetCombatantId = targetCombatantId;
        this.targetsAll = targetsAll;
        this.name = name;
        this.templateId = templateId;
        this.actionType = actionType;
        this.position = position;
        this.notes = notes;
    }

    public int getActionId() {
        return actionId;
    }

    public void setActionId(int actionId) {
        this.actionId = actionId;
    }

    public int getRowId() {
        return rowId;
    }

    public void setRowId(int rowId) {
        this.rowId = rowId;
    }

    public int getCombatantId() {
        return combatantId;
    }

    public void setCombatantId(int combatantId) {
        this.combatantId = combatantId;
    }

    public Integer getTargetCombatantId() {
        return targetCombatantId;
    }

    public void setTargetCombatantId(Integer targetCombatantId) {
        this.targetCombatantId = targetCombatantId;
    }

    public boolean isTargetsAll() {
        return targetsAll;
    }

    public void setTargetsAll(boolean targetsAll) {
        this.targetsAll = targetsAll;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}