package com.example.choreoforge.database;

import android.content.Context;

import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.choreoforge.database.movement.MovementLibrarySeeder;

public class DatabaseProvider {

    private static ChoreoForgeDatabase instance;

    private static final Migration MIGRATION_4_5 =
            new Migration(4, 5) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "ALTER TABLE scenes " +
                                    "ADD COLUMN numberOfFighters INTEGER NOT NULL DEFAULT 0"
                    );

                    database.execSQL(
                            "ALTER TABLE scenes " +
                                    "ADD COLUMN weaponClassification TEXT NOT NULL DEFAULT 'Unspecified'"
                    );
                }
            };

    private static final Migration MIGRATION_5_6 =
            new Migration(5, 6) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "ALTER TABLE sequences " +
                                    "ADD COLUMN position INTEGER NOT NULL DEFAULT 0"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS combatants (" +
                                    "combatantId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "sceneId INTEGER NOT NULL, " +
                                    "letter TEXT, " +
                                    "name TEXT, " +
                                    "position INTEGER NOT NULL, " +
                                    "FOREIGN KEY(sceneId) REFERENCES productions(sceneId) ON DELETE CASCADE)"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_combatants_sceneId " +
                                    "ON combatants(sceneId)"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS choreo_rows (" +
                                    "rowId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "sequenceId INTEGER NOT NULL, " +
                                    "countLabel TEXT, " +
                                    "position INTEGER NOT NULL, " +
                                    "simultaneous INTEGER NOT NULL, " +
                                    "FOREIGN KEY(sequenceId) REFERENCES sequences(sequenceId) ON DELETE CASCADE)"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_choreo_rows_sequenceId " +
                                    "ON choreo_rows(sequenceId)"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS choreo_actions (" +
                                    "actionId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "rowId INTEGER NOT NULL, " +
                                    "combatantId INTEGER NOT NULL, " +
                                    "targetCombatantId INTEGER, " +
                                    "targetsAll INTEGER NOT NULL, " +
                                    "name TEXT, " +
                                    "templateId INTEGER, " +
                                    "actionType TEXT, " +
                                    "position INTEGER NOT NULL, " +
                                    "notes TEXT, " +
                                    "FOREIGN KEY(rowId) REFERENCES choreo_rows(rowId) ON DELETE CASCADE, " +
                                    "FOREIGN KEY(combatantId) REFERENCES combatants(combatantId) ON DELETE CASCADE, " +
                                    "FOREIGN KEY(targetCombatantId) REFERENCES combatants(combatantId) ON DELETE SET NULL)"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_choreo_actions_rowId " +
                                    "ON choreo_actions(rowId)"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_choreo_actions_combatantId " +
                                    "ON choreo_actions(combatantId)"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_choreo_actions_targetCombatantId " +
                                    "ON choreo_actions(targetCombatantId)"
                    );
                }
            };

    private static final Migration MIGRATION_6_7 =
            new Migration(6, 7) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL("ALTER TABLE combatants ADD COLUMN weaponClassification TEXT");

                    database.execSQL(
                            "UPDATE combatants SET weaponClassification = (" +
                                    "SELECT weaponClassification FROM scenes " +
                                    "WHERE scenes.sceneId = combatants.sceneId)"
                    );
                }
            };

    private static final Migration MIGRATION_7_8 =
            new Migration(7, 8) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "ALTER TABLE sequences " +
                                    "ADD COLUMN continueCountFromPrevious INTEGER NOT NULL DEFAULT 0"
                    );
                }
            };

    private static final Migration MIGRATION_8_9 =
            new Migration(8, 9) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL("UPDATE sequences SET continueCountFromPrevious = 1");
                }
            };

    private static final Migration MIGRATION_9_10 =
            new Migration(9, 10) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "ALTER TABLE productions RENAME TO scenes"
                    );

                    database.execSQL(
                            "ALTER TABLE scenes RENAME COLUMN productionId TO sceneId"
                    );

                    database.execSQL(
                            "ALTER TABLE sequences RENAME COLUMN productionId TO sceneId"
                    );

                    database.execSQL(
                            "ALTER TABLE combatants RENAME COLUMN productionId TO sceneId"
                    );

                    database.execSQL(
                            "DROP INDEX IF EXISTS index_sequences_productionId"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_sequences_sceneId " +
                                    "ON sequences(sceneId)"
                    );

                    database.execSQL(
                            "DROP INDEX IF EXISTS index_combatants_productionId"
                    );

                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS index_combatants_sceneId " +
                                    "ON combatants(sceneId)"
                    );
                }
            };

    public static synchronized ChoreoForgeDatabase getDatabase(Context context) {        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            ChoreoForgeDatabase.class,
                            "choreoforge_database")
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
                            MIGRATION_8_9, MIGRATION_9_10)
                    .addCallback(new RoomDatabase.Callback() {
                        @Override
                        public void onOpen(SupportSQLiteDatabase db) {
                            super.onOpen(db);
                            MovementLibrarySeeder.seed(db);
                        }
                    })
                    .build();
        }

        return instance;
    }

    public static synchronized void setDatabaseForTesting(
            ChoreoForgeDatabase testDatabase) {
        instance = testDatabase;
    }

    public static synchronized void clearDatabaseForTesting() {
        instance = null;
    }
}