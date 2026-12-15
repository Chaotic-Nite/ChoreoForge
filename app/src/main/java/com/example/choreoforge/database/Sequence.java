package com.example.choreoforge.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sequences",
        foreignKeys = {
                @ForeignKey(
                        entity = Scene.class,
                        parentColumns = "sceneId",
                        childColumns = "sceneId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("sceneId")
        }
)
public class Sequence {

    @PrimaryKey(autoGenerate = true)
    private int sequenceId;

    private int sceneId;
    private String name;
    private String description;

    private int position;

    @ColumnInfo(defaultValue = "0")
    private boolean continueCountFromPrevious = true;

    public Sequence(int sceneId, String name, String description, int position) {
        this.sceneId = sceneId;
        this.name = name;
        this.description = description;
        this.position = position;
    }

    public int getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(int sequenceId) {
        this.sequenceId = sequenceId;
    }

    public int getSceneId() {
        return sceneId;
    }

    public void setSceneId(int sceneId) {
        this.sceneId = sceneId;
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

    public int getPosition() { return position; }

    public void setPosition(int position) { this.position = position; }

    public boolean isContinueCountFromPrevious() {
        return continueCountFromPrevious;
    }

    public void setContinueCountFromPrevious(boolean continueCountFromPrevious) {
        this.continueCountFromPrevious = continueCountFromPrevious;
    }
}