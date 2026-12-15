package com.example.choreoforge.dao.movement;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.choreoforge.database.movement.MovementConnection;

import java.util.List;

@Dao
public interface MovementConnectionDao {

    @Insert
    long insert(MovementConnection connection);

    @Delete
    void delete(MovementConnection connection);

    @Query("SELECT * FROM movement_connections WHERE sourceTemplateId = :templateId")
    List<MovementConnection> getConnectionsForTemplate(int templateId);

    @Query("SELECT * FROM movement_connections WHERE sourceTemplateId = :templateId " +
            "AND connectionType = :type")
    List<MovementConnection> getConnectionsByType(int templateId, String type);

    @Query("DELETE FROM movement_connections WHERE sourceTemplateId = :templateId " +
            "AND connectionType = 'Response'")
    void deleteResponsesForTemplate(int templateId);

    @Transaction
    default void replaceResponsesForTemplate(int sourceTemplateId, List<Integer> responseTemplateIds) {
        deleteResponsesForTemplate(sourceTemplateId);

        for (Integer responseId : responseTemplateIds) {
            MovementConnection connection = new MovementConnection(sourceTemplateId, responseId,"Response");

            insert(connection);
        }
    }
}