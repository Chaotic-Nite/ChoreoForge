package com.example.choreoforge.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.choreoforge.database.Scene;

import java.util.List;

@Dao
public interface SceneDao {

    @Insert
    long insert(Scene scene);

    @Update
    void update(Scene scene);

    @Delete
    void delete(Scene scene);

    @Query("SELECT * FROM scenes ORDER BY name ASC")
    List<Scene> getAllScenes();

    @Query("SELECT * FROM scenes WHERE sceneId = :id")
    Scene getSceneById(int id);

    @Query("SELECT * FROM scenes WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    List<Scene> searchScenes(String searchQuery);
}