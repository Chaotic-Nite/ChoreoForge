package com.example.choreoforge.database.movement;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.example.choreoforge.database.Sequence;

@Entity(
        tableName = "movements",
        foreignKeys = {
                @ForeignKey(
                        entity = Sequence.class,
                        parentColumns = "sequenceId",
                        childColumns = "sequenceId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("sequenceId")
        }
)
public class Movement {

    @PrimaryKey(autoGenerate = true)
    private int movementId;

    private int sequenceId;
    private Integer templateId;

    private String name;
    private String description;
    private String category;
    private String performers;
    private String weaponsProps;
    private int position;
    private boolean usesOffHand;
    private String offHandAction;
    private String offHandNotes;

    public Movement(int sequenceId, Integer templateId, String name,
                    String description, String category, String performers,
                    String weaponsProps, int position, boolean usesOffHand,
                    String offHandAction, String offHandNotes) {
        this.sequenceId = sequenceId;
        this.templateId = templateId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.performers = performers;
        this.weaponsProps = weaponsProps;
        this.position = position;
        this.usesOffHand = usesOffHand;
        this.offHandAction = offHandAction;
        this.offHandNotes = offHandNotes;
    }

    public int getMovementId() {
        return movementId;
    }

    public void setMovementId(int movementId) {
        this.movementId = movementId;
    }

    public int getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(int sequenceId) {
        this.sequenceId = sequenceId;
    }

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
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

    public String getPerformers() {
        return performers;
    }

    public void setPerformers(String performers) {
        this.performers = performers;
    }

    public String getWeaponsProps() {
        return weaponsProps;
    }

    public void setWeaponsProps(String weaponsProps) {
        this.weaponsProps = weaponsProps;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public boolean isUsesOffHand() {
        return usesOffHand;
    }

    public void setUsesOffHand(boolean usesOffHand) {
        this.usesOffHand = usesOffHand;
    }

    public String getOffHandAction() {
        return offHandAction;
    }

    public void setOffHandAction(String offHandAction) {
        this.offHandAction = offHandAction;
    }

    public String getOffHandNotes() {
        return offHandNotes;
    }

    public void setOffHandNotes(String offHandNotes) {
        this.offHandNotes = offHandNotes;
    }
}