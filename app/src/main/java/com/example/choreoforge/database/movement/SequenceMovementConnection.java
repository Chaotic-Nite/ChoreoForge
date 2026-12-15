package com.example.choreoforge.database.movement;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sequence_movement_connections",
        foreignKeys = {
                @ForeignKey(
                        entity = Movement.class,
                        parentColumns = "movementId",
                        childColumns = "sourceMovementId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Movement.class,
                        parentColumns = "movementId",
                        childColumns = "responseMovementId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("sourceMovementId"),
                @Index("responseMovementId")
        }
)
public class SequenceMovementConnection {

    @PrimaryKey(autoGenerate = true)
    private int connectionId;

    private int sourceMovementId;
    private int responseMovementId;
    private String connectionType;

    public SequenceMovementConnection(int sourceMovementId,
                                      int responseMovementId,
                                      String connectionType) {
        this.sourceMovementId = sourceMovementId;
        this.responseMovementId = responseMovementId;
        this.connectionType = connectionType;
    }

    public int getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(int connectionId) {
        this.connectionId = connectionId;
    }

    public int getSourceMovementId() {
        return sourceMovementId;
    }

    public void setSourceMovementId(int sourceMovementId) {
        this.sourceMovementId = sourceMovementId;
    }

    public int getResponseMovementId() {
        return responseMovementId;
    }

    public void setResponseMovementId(int responseMovementId) {
        this.responseMovementId = responseMovementId;
    }

    public String getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(String connectionType) {
        this.connectionType = connectionType;
    }
}