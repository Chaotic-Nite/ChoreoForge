package com.example.choreoforge.database.movement;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "movement_connections",
        foreignKeys = {
                @ForeignKey(
                        entity = MovementTemplate.class,
                        parentColumns = "templateId",
                        childColumns = "sourceTemplateId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = MovementTemplate.class,
                        parentColumns = "templateId",
                        childColumns = "responseTemplateId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("sourceTemplateId"),
                @Index("responseTemplateId")
        }
)
public class MovementConnection {

    @PrimaryKey(autoGenerate = true)
    private int connectionId;

    private int sourceTemplateId;
    private int responseTemplateId;
    private String connectionType;

    public MovementConnection(int sourceTemplateId, int responseTemplateId, String connectionType) {
        this.sourceTemplateId = sourceTemplateId;
        this.responseTemplateId = responseTemplateId;
        this.connectionType = connectionType;
    }

    public int getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(int connectionId) {
        this.connectionId = connectionId;
    }

    public int getSourceTemplateId() {
        return sourceTemplateId;
    }

    public void setSourceTemplateId(int sourceTemplateId) {
        this.sourceTemplateId = sourceTemplateId;
    }

    public int getResponseTemplateId() {
        return responseTemplateId;
    }

    public void setResponseTemplateId(int responseTemplateId) {
        this.responseTemplateId = responseTemplateId;
    }

    public String getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(String connectionType) {
        this.connectionType = connectionType;
    }
}