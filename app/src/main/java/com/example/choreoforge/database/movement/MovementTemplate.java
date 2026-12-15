package com.example.choreoforge.database.movement;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movement_templates")
public class MovementTemplate {

    @PrimaryKey(autoGenerate = true)
    private int templateId;

    private String name;
    private String description;
    private String category;

    private boolean requiresEdgeCheck;
    private boolean supportsOffHand;
    private String usageNotes;

    @ColumnInfo(defaultValue = "0")
    private boolean isCustom;

    public MovementTemplate(String name, String description, String category,
                            boolean requiresEdgeCheck, boolean supportsOffHand,
                            String usageNotes, boolean isCustom) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.requiresEdgeCheck = requiresEdgeCheck;
        this.supportsOffHand = supportsOffHand;
        this.usageNotes = usageNotes;
        this.isCustom = isCustom;
    }

    public int getTemplateId() {
        return templateId;
    }

    public void setTemplateId(int templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isRequiresEdgeCheck() {
        return requiresEdgeCheck;
    }

    public void setRequiresEdgeCheck(boolean requiresEdgeCheck) {
        this.requiresEdgeCheck = requiresEdgeCheck;
    }

    public boolean isSupportsOffHand() {
        return supportsOffHand;
    }

    public void setSupportsOffHand(boolean supportsOffHand) {
        this.supportsOffHand = supportsOffHand;
    }

    public String getUsageNotes() {
        return usageNotes;
    }

    public void setUsageNotes(String usageNotes) {
        this.usageNotes = usageNotes;
    }

    public boolean isCustom() {
        return isCustom;
    }

    public void setCustom(boolean custom) {
        isCustom = custom;
    }
}