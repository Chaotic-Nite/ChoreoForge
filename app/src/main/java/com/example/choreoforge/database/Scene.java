package com.example.choreoforge.database;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scenes")
public class Scene {

    @PrimaryKey(autoGenerate = true)
    private int sceneId;

    private String name;
    private String description;
    @ColumnInfo(defaultValue = "0")
    private int numberOfFighters;

    @ColumnInfo(defaultValue = "'Unspecified'")
    @NonNull
    private String weaponClassification;

    public Scene(String name, String description,
                 int numberOfFighters, String weaponClassification) {
        this.name = name;
        this.description = description;
        this.numberOfFighters = numberOfFighters;
        this.weaponClassification = weaponClassification;
    }

    public int getSceneId() {
        return sceneId;
    }

    public void setSceneId(int sceneId) {
        this.sceneId = sceneId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getNumberOfFighters() {
        return numberOfFighters;
    }

    public void setNumberOfFighters(int numberOfFighters) {
        this.numberOfFighters = numberOfFighters;
    }

    @NonNull
    public String getWeaponClassification() {
        return weaponClassification;
    }

    public void setWeaponClassification(@NonNull String weaponClassification) {
        this.weaponClassification = weaponClassification;
    }
}