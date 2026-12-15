package com.example.choreoforge.database;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.database.movement.MovementLibrarySeeder;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ChoreoForgeDatabaseTest {

    private ChoreoForgeDatabase database;

    @Before
    public void createDatabase() {
        Context context = ApplicationProvider.getApplicationContext();

        database = Room.inMemoryDatabaseBuilder(context, ChoreoForgeDatabase.class)
                .allowMainThreadQueries()
                .addCallback(new androidx.room.RoomDatabase.Callback() {
                    @Override
                    public void onOpen(SupportSQLiteDatabase db) {
                        super.onOpen(db);
                        MovementLibrarySeeder.seed(db);
                    }
                })
                .build();
    }

    @After
    public void closeDatabase() {
        if (database != null) {
            database.close();
        }
    }

    @Test
    public void databaseCanBeCreated() {
        assertNotNull(database);
    }

    @Test
    public void allDaosAreAvailable() {
        assertNotNull(database.sceneDao());
        assertNotNull(database.sequenceDao());
        assertNotNull(database.movementDao());
        assertNotNull(database.movementTemplateDao());
        assertNotNull(database.movementConnectionDao());
        assertNotNull(database.sequenceMovementConnectionDao());
        assertNotNull(database.combatantDao());
        assertNotNull(database.choreoRowDao());
        assertNotNull(database.choreoActionDao());
    }

    @Test
    public void allExpectedTablesExist() {
        SupportSQLiteDatabase sqlDatabase =
                database.getOpenHelper().getReadableDatabase();

        String[] expectedTables = {
                "scenes",
                "sequences",
                "movements",
                "movement_templates",
                "movement_connections",
                "sequence_movement_connections",
                "combatants",
                "choreo_rows",
                "choreo_actions"
        };

        for (String table : expectedTables) {
            boolean tableExists = false;

            try (android.database.Cursor cursor = sqlDatabase.query("SELECT name FROM sqlite_master " +
                            "WHERE type='table' AND name=?",
                    new Object[]{table})) {
                tableExists = cursor.moveToFirst();
            }

            assertTrue("Expected database table does not exist: " + table, tableExists);
        }
    }
}