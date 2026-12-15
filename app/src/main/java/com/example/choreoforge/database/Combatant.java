package com.example.choreoforge.database;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "combatants",
        foreignKeys = {
                @ForeignKey(
                        entity = Scene.class,
                        parentColumns = "sceneId",
                        childColumns = "sceneId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("sceneId")
        }
)
public class Combatant {

    @PrimaryKey(autoGenerate = true)
    private int combatantId;

    private int sceneId;
    private String letter;
    private String name;
    private String weaponClassification;
    private int position;

    public Combatant(int sceneId, String letter, String name,
                     String weaponClassification, int position) {
        this.sceneId = sceneId;
        this.letter = letter;
        this.name = name;
        this.weaponClassification = weaponClassification;
        this.position = position;
    }

    @Ignore
    public Combatant(int sceneId, String letter, String name, int position) {
        this(sceneId, letter, name, "Unspecified", position);
    }

    public int getCombatantId() {
        return combatantId;
    }

    public void setCombatantId(int combatantId) {
        this.combatantId = combatantId;
    }

    public int getSceneId() {
        return sceneId;
    }

    public void setSceneId(int sceneId) {
        this.sceneId = sceneId;
    }

    public String getLetter() {
        return letter;
    }

    public void setLetter(String letter) {
        this.letter = letter;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeaponClassification() {
        return weaponClassification;
    }

    public void setWeaponClassification(String weaponClassification) {
        this.weaponClassification = weaponClassification;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}