package com.example.choreoforge.dao;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.choreoforge.database.ChoreoForgeDatabase;
import com.example.choreoforge.database.Scene;
import com.example.choreoforge.database.Sequence;
import com.example.choreoforge.database.Combatant;
import com.example.choreoforge.database.ChoreoRow;

import org.junit.After;
import org.junit.Before;

public abstract class BaseDaoTest {

    protected ChoreoForgeDatabase database;

    @Before
    public void createDatabase() {
        Context context = ApplicationProvider.getApplicationContext();

        database = Room.inMemoryDatabaseBuilder(context, ChoreoForgeDatabase.class).allowMainThreadQueries().build();
    }

    @After
    public void closeDatabase() {
        if (database != null) {
            database.close();
        }
    }

    protected int createScene(String name) {
        Scene scene = new Scene(name, "Test scene", 2, "Rapier");

        return (int) database.sceneDao().insert(scene);
    }

    protected int createSequence(int sceneId, String name, int position) {
        Sequence sequence = new Sequence(sceneId, name, "Test sequence", position);

        return (int) database.sequenceDao().insert(sequence);
    }

    protected int createCombatant(int sceneId, String letter, String name, int position) {
        Combatant combatant = new Combatant(sceneId, letter, name, "Rapier",  position);

        return (int) database.combatantDao().insert(combatant);
    }

    protected int createRow(int sequenceId, String countLabel, int position) {
        ChoreoRow row = new ChoreoRow(sequenceId, countLabel, position, false);

        return (int) database.choreoRowDao().insert(row);
    }
}