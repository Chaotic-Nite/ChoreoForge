package com.example.choreoforge.dao.movement;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.choreoforge.database.movement.Movement;

import java.util.List;

@Dao
public interface MovementDao {

    @Insert
    long insert(Movement movement);

    @Update
    void update(Movement movement);

    @Delete
    void delete(Movement movement);

    @Query("SELECT * FROM movements WHERE sequenceId = :sequenceId ORDER BY position ASC")
    List<Movement> getMovementsForSequence(int sequenceId);

    @Query("SELECT * FROM movements WHERE movementId = :id")
    Movement getMovementById(int id);

    @Query("SELECT * FROM movements WHERE name LIKE '%' || :searchQuery || '%' " +
            "OR description LIKE '%' || :searchQuery || '%' " +
            "OR category LIKE '%' || :searchQuery || '%' ORDER BY position ASC")
    List<Movement> searchMovements(String searchQuery);

    @Query("SELECT MAX(position) FROM movements WHERE sequenceId = :sequenceId")
    Integer getLastPosition(int sequenceId);
}