package com.example.choreoforge.database;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "choreo_rows",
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
public class ChoreoRow {

    @PrimaryKey(autoGenerate = true)
    private int rowId;

    private int sequenceId;
    private String countLabel;
    private int position;
    private boolean simultaneous;

    public ChoreoRow(int sequenceId, String countLabel,
                     int position, boolean simultaneous) {
        this.sequenceId = sequenceId;
        this.countLabel = countLabel;
        this.position = position;
        this.simultaneous = simultaneous;
    }

    public int getRowId() {
        return rowId;
    }

    public void setRowId(int rowId) {
        this.rowId = rowId;
    }

    public int getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(int sequenceId) {
        this.sequenceId = sequenceId;
    }

    public String getCountLabel() {
        return countLabel;
    }

    public void setCountLabel(String countLabel) {
        this.countLabel = countLabel;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public boolean isSimultaneous() {
        return simultaneous;
    }

    public void setSimultaneous(boolean simultaneous) {
        this.simultaneous = simultaneous;
    }
}