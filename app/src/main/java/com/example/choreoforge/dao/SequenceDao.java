package com.example.choreoforge.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.choreoforge.database.Sequence;

import java.util.List;

@Dao
public interface SequenceDao {

    @Insert
    long insert(Sequence sequence);

    @Update
    void update(Sequence sequence);

    @Delete
    void delete(Sequence sequence);

    @Query("SELECT * FROM sequences WHERE sceneId = :sceneId ORDER BY position ASC")
    List<Sequence> getSequencesForScene(int sceneId);

    @Query("SELECT * FROM sequences WHERE sequenceId = :id")
    Sequence getSequenceById(int id);

    @Query("SELECT * FROM sequences WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    List<Sequence> searchSequences(String searchQuery);
}