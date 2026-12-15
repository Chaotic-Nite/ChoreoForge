package com.example.choreoforge.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Query;

import com.example.choreoforge.database.ChoreoRow;

import java.util.List;

@Dao
public interface ChoreoRowDao {

    @Insert
    long insert(ChoreoRow row);

    @Update
    void update(ChoreoRow row);

    @Delete
    void delete(ChoreoRow row);

    @Query("SELECT * FROM choreo_rows WHERE sequenceId = :sequenceId ORDER BY position ASC")
    List<ChoreoRow> getRowsForSequence(int sequenceId);

    @Query("SELECT * FROM choreo_rows WHERE rowId = :id")
    ChoreoRow getRowById(int id);

    @Query("SELECT MAX(position) FROM choreo_rows WHERE sequenceId = :sequenceId")
    Integer getLastPosition(int sequenceId);
}