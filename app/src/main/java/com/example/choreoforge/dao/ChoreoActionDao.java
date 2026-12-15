package com.example.choreoforge.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Query;

import com.example.choreoforge.database.ChoreoAction;

import java.util.List;

@Dao
public interface ChoreoActionDao {

    @Insert
    long insert(ChoreoAction action);

    @Update
    void update(ChoreoAction action);

    @Delete
    void delete(ChoreoAction action);

    @Query("SELECT choreo_actions.* FROM choreo_actions " +
            "INNER JOIN combatants ON choreo_actions.combatantId = combatants.combatantId " +
            "WHERE choreo_actions.rowId = :rowId " +
            "ORDER BY combatants.position ASC, choreo_actions.position ASC")
    List<ChoreoAction> getActionsForRow(int rowId);

    @Query("SELECT * FROM choreo_actions WHERE combatantId = :combatantId ORDER BY position ASC")
    List<ChoreoAction> getActionsForCombatant(int combatantId);

    @Query("SELECT * FROM choreo_actions WHERE actionId = :id")
    ChoreoAction getActionById(int id);

    @Query("SELECT COUNT(*) FROM choreo_actions " +
            "INNER JOIN choreo_rows ON choreo_actions.rowId = choreo_rows.rowId " +
            "INNER JOIN sequences ON choreo_rows.sequenceId = sequences.sequenceId " +
            "WHERE sequences.sceneId = :sceneId " +
            "AND (choreo_actions.combatantId = :combatantId " +
            "OR choreo_actions.targetCombatantId = :combatantId)")
    int countActionsForCombatantInScene(int combatantId, int sceneId);

    @Query("DELETE FROM choreo_actions WHERE rowId = :rowId")
    void deleteActionsForRow(int rowId);
}