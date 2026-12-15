package com.example.choreoforge.dao.movement;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.choreoforge.database.movement.MovementTemplate;

import java.util.List;

@Dao
public interface MovementTemplateDao {

    @Insert
    long insert(MovementTemplate template);

    @Update
    void update(MovementTemplate template);

    @Delete
    void delete(MovementTemplate template);

    @Query("SELECT * FROM movement_templates ORDER BY category, name")
    List<MovementTemplate> getAllTemplates();

    @Query("SELECT * FROM movement_templates WHERE category = :category ORDER BY name")
    List<MovementTemplate> getTemplatesByCategory(String category);

    @Query("SELECT * FROM movement_templates WHERE name LIKE '%' || :searchQuery || '%' " +
            "OR description LIKE '%' || :searchQuery || '%' " +
            "OR category LIKE '%' || :searchQuery || '%' ORDER BY name")
    List<MovementTemplate> searchTemplates(String searchQuery);

    @Query("SELECT * FROM movement_templates WHERE templateId = :templateId")
    MovementTemplate getTemplateById(int templateId);

    @Query("SELECT * FROM movement_templates WHERE isCustom = 1 ORDER BY name")
    List<MovementTemplate> getCustomTemplates();

    @Query("SELECT * FROM movement_templates WHERE isCustom = 0 ORDER BY category, name")
    List<MovementTemplate> getStandardTemplates();
}