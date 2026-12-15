package com.example.choreoforge.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.choreoforge.dao.ChoreoActionDao;
import com.example.choreoforge.dao.ChoreoRowDao;
import com.example.choreoforge.dao.CombatantDao;
import com.example.choreoforge.dao.SceneDao;
import com.example.choreoforge.dao.SequenceDao;
import com.example.choreoforge.dao.movement.MovementConnectionDao;
import com.example.choreoforge.dao.movement.MovementDao;
import com.example.choreoforge.dao.movement.MovementTemplateDao;
import com.example.choreoforge.dao.movement.SequenceMovementConnectionDao;
import com.example.choreoforge.database.movement.Movement;
import com.example.choreoforge.database.movement.MovementConnection;
import com.example.choreoforge.database.movement.MovementTemplate;
import com.example.choreoforge.database.movement.SequenceMovementConnection;

@Database(
        entities = {
                Scene.class,
                Sequence.class,
                Movement.class,
                MovementTemplate.class,
                MovementConnection.class,
                SequenceMovementConnection.class,
                Combatant.class,
                ChoreoRow.class,
                ChoreoAction.class
        },
        version = 10,
        exportSchema = false
)
public abstract class ChoreoForgeDatabase extends RoomDatabase {

    public abstract SceneDao sceneDao();

    public abstract SequenceDao sequenceDao();

    public abstract MovementDao movementDao();

    public abstract MovementTemplateDao movementTemplateDao();

    public abstract MovementConnectionDao movementConnectionDao();

    public abstract SequenceMovementConnectionDao sequenceMovementConnectionDao();

    public abstract CombatantDao combatantDao();

    public abstract ChoreoRowDao choreoRowDao();

    public abstract ChoreoActionDao choreoActionDao();
}