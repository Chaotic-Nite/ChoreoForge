package com.example.choreoforge.dao.movement;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.choreoforge.database.movement.SequenceMovementConnection;

import java.util.List;

@Dao
public interface SequenceMovementConnectionDao {

    @Insert
    long insert(SequenceMovementConnection connection);

    @Delete
    void delete(SequenceMovementConnection connection);

    @Query("SELECT * FROM sequence_movement_connections WHERE sourceMovementId = :movementId")
    List<SequenceMovementConnection> getResponsesForMovement(int movementId);

    @Query("SELECT * FROM sequence_movement_connections WHERE responseMovementId = :movementId")
    List<SequenceMovementConnection> getSourcesForMovement(int movementId);
}