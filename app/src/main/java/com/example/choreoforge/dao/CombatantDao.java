package com.example.choreoforge.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Query;

import com.example.choreoforge.database.Combatant;

import java.util.List;

@Dao
public interface CombatantDao {

    @Insert
    long insert(Combatant combatant);

    @Update
    void update(Combatant combatant);

    @Delete
    void delete(Combatant combatant);

    @Query("SELECT * FROM combatants WHERE sceneId = :sceneId ORDER BY position ASC")
    List<Combatant> getCombatantsForScene(int sceneId);

    @Query("SELECT * FROM combatants WHERE combatantId = :id")
    Combatant getCombatantById(int id);
}