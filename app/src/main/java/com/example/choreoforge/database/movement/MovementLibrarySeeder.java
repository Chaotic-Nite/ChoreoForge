package com.example.choreoforge.database.movement;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.HashMap;
import java.util.Map;

public class MovementLibrarySeeder {

    public static void seed(SupportSQLiteDatabase db) {

        Map<String, Long> templates = new HashMap<>();

        // Attack movements
        addTemplate(db, templates, "Cut 1", "Attack",
                "A cutting attack directed toward the opponent's left leg.",
                "Edge checker can be enabled or disabled.");

        addTemplate(db, templates, "Thrust 1", "Attack",
                "A thrusting attack directed toward the opponent's left leg.",
                null);

        addTemplate(db, templates, "Cut 2", "Attack",
                "A cutting attack directed toward the opponent's right leg.",
                "Edge checker can be enabled or disabled.");

        addTemplate(db, templates, "Thrust 2", "Attack",
                "A thrusting attack directed toward the opponent's right leg.",
                null);

        addTemplate(db, templates, "Cut 3", "Attack",
                "A cutting attack directed toward the opponent's right arm.",
                "Edge checker can be enabled or disabled.");

        addTemplate(db, templates, "Thrust 3", "Attack",
                "A thrusting attack directed toward the opponent's right arm.",
                null);

        addTemplate(db, templates, "Cut 4", "Attack",
                "A cutting attack directed toward the opponent's left arm.",
                "Edge checker can be enabled or disabled.");

        addTemplate(db, templates, "Thrust 4", "Attack",
                "A thrusting attack directed toward the opponent's left arm.",
                null);

        addTemplate(db, templates, "Cut 5", "Attack",
                "A cutting attack directed above the opponent's head.",
                null);

        addTemplate(db, templates, "Slash left-right downwards",
                "Attack",
                "A downward diagonal slash traveling from left to right.",
                null);

        addTemplate(db, templates, "Slash right-left downwards",
                "Attack",
                "A downward diagonal slash traveling from right to left.",
                null);

        addTemplate(db, templates, "Slash left-right upwards",
                "Attack",
                "An upward diagonal slash traveling from left to right.",
                null);

        addTemplate(db, templates, "Slash right-left upwards",
                "Attack",
                "An upward diagonal slash traveling from right to left.",
                null);

        addTemplate(db, templates, "Slash right-left center body",
                "Attack",
                "A horizontal slash traveling from right to left across the center of the body.",
                null);

        addTemplate(db, templates, "Slash right-left center head",
                "Attack",
                "A horizontal slash traveling from right to left across the head.",
                null);

        addTemplate(db, templates, "Punto Reverso", "Attack", "Stepping left" +
                " off line thrusting towards 2 or 3.", null);

        addTemplate(db, templates, "Punto Mandritti", "Attack", "Stepping right" +
                " off line thrusting towards 1 or 4.", null);

        // Defensive movements
        addTemplate(db, templates, "Parry 1", "Defense",
                "Defending the low inside line with the point down, " +
                        "the hand in inverted half supination with the thumb down.",
                null);

        addTemplate(db, templates, "Parry 2", "Defense",
                "Defending the low outside line with the point down, " +
                        "the hand in pronation.", null);

        addTemplate(db, templates, "Parry 3", "Defense",
                "Defending the high outside line with the point up, " +
                        "the hand in pronation.", null);

        addTemplate(db, templates, "Parry 4", "Defense",
                "Defending the high inside line with the point up, " +
                        "the hand in supination.", null);

        addTemplate(db, templates, "Parry 5", "Defense",
                "Defending the head with the blade held above the head, " +
                        "the hand and hilt on the weapon-bearing side.", null);

        addTemplate(db, templates, "Parry 5a", "Defense",
                "Defending the head with the blade held above the head, " +
                        "the hand and hilt on the non-weapon-bearing side.", null);

        addTemplate(db, templates, "Parry 6", "Defense",
                "Defending the high outside line with the point up, " +
                        "the hand in supination (blocking with the false edge).",
                null);

        addTemplate(db, templates, "Parry 7", "Defense",
                "Defending the low inside line with the point down, " +
                        "the hand in supination.", null);

        addTemplate(db, templates, "Parry 8", "Defense",
                "Defending the low outside line with the point down, " +
                        "the hand in supination.", null);

        addTemplate(db, templates, "Evade", "Defense", "Moving the body " +
                "outside of the partner's fighting distance or striking range to avoid an attack.",
                null);
        addTemplate(db, templates, "Duck", "Defense",
                "Lowering the body's mass by bending or squatting while remaining " +
                        "within the partner's fighting distance. The body moves below its " +
                        "initial position to avoid an attack.",
                null);

        // Suggested responses
        addConnection(db, templates, "Cut 1", "Parry 1");
        addConnection(db, templates, "Cut 1", "Parry 7");

        addConnection(db, templates, "Thrust 1", "Parry 1");
        addConnection(db, templates, "Thrust 1", "Parry 7");

        addConnection(db, templates, "Cut 2", "Parry 2");
        addConnection(db, templates, "Cut 2", "Parry 8");

        addConnection(db, templates, "Thrust 2", "Parry 2");
        addConnection(db, templates, "Thrust 2", "Parry 8");

        addConnection(db, templates, "Cut 3", "Parry 3");
        addConnection(db, templates, "Cut 3", "Parry 6");

        addConnection(db, templates, "Thrust 3", "Parry 3");
        addConnection(db, templates, "Thrust 3", "Parry 6");

        addConnection(db, templates, "Cut 4", "Parry 4");
        addConnection(db, templates, "Thrust 4", "Parry 4");

        addConnection(db, templates, "Cut 5", "Parry 5");
        addConnection(db, templates, "Cut 5", "Parry 5a");

        addConnection(db, templates, "Slash left-right downwards", "Parry 4");
        addConnection(db, templates, "Slash right-left downwards", "Parry 3");

        addConnection(db, templates, "Slash left-right upwards", "Parry 1");
        addConnection(db, templates, "Slash left-right upwards", "Thwart");

        addConnection(db, templates, "Slash right-left upwards", "Parry 2");
        addConnection(db, templates, "Slash right-left upwards", "Thwart");

        addConnection(db, templates, "Slash right-left center body", "Parry 3");
        addConnection(db, templates, "Slash right-left center body", "Parry 4");
        addConnection(db, templates, "Slash right-left center body", "Evade");

        addConnection(db, templates, "Slash right-left center head", "Parry 3");
        addConnection(db, templates, "Slash right-left center head", "Parry 4");
        addConnection(db, templates, "Slash right-left center head", "Duck");

        addConnection(db, templates, "Punto Reverso", "Parry 3");
        addConnection(db, templates, "Punto Reverso", "Parry 2");

        addConnection(db, templates, "Punto Mandritti", "Parry 1");
        addConnection(db, templates, "Punto Mandritti", "Parry 4");

        // General terms
        addTemplate(db, templates, "Attacker (Aggressor)", "General",
                "The actor or combatant who initiates the offensive action or attack.",
                null);

        addTemplate(db, templates, "Cue", "General",
                "A physical action or event that is a signal for someone to do something.",
                null);

        addTemplate(db, templates, "Cue-Reaction-Action", "General",
                "A basic stage combat principle used to achieve a safe and dramatically " +
                        "effective sequence of events.", null);

        addTemplate(db, templates, "En Garde", "General",
                "The basic physical ready position of a combatant.", null);

        addTemplate(db, templates, "Eye Contact", "General",
                "A look to one's partner to assure mutual awareness and readiness to " +
                        "perform the techniques.", null);

        addTemplate(db, templates, "Avoidance", "General",
                "To dodge an attack with movement of the body and/or feet vertically, " +
                        "horizontally, or diagonally.", null);

        addTemplate(db, templates, "Expulsion", "General",
                "Using the energy and movement of a Check or Prise de Fer to throw or " +
                        "fling the opposing arm and/or weapon aside.", null);

        addTemplate(db, templates, "Knap", "General",
                "A technique for creating the sound of impact of a strike.",
                null);

        addTemplate(db, templates, "Pronation", "General",
                "The palm is turned down.", null);

        addTemplate(db, templates, "Supination", "General",
                "The palm is turned up.", null);

        addTemplate(db, templates, "Half Supination", "General",
                "The thumb is up and the palm is inward.", null);

        addTemplate(db, templates, "Inverted Half Supination", "General",
                "The thumb is down and the palm is outward.", null);

        addTemplate(db, templates, "Lines of Attack or Defense", "General",
                "The areas delineated by the intersection of the Vertical Center Line and " +
                        "the Horizontal Center Line based on the position of the weapon-bearing hand.",
                null);

        addTemplate(db, templates, "High Line", "General",
                "The area of attack and defense located above the Horizontal Center Line.",
                null);

        addTemplate(db, templates, "Inside Line", "General",
                "The area of attack and defense opposite of the weapon-bearing side.",
                null);

        addTemplate(db, templates, "Low Line", "General",
                "The area of attack and defense located below the Horizontal Center Line.",
                null);

        addTemplate(db, templates, "Outside Line", "General",
                "The area of attack and defense located on the weapon-bearing side.",
                null);

        addTemplate(db, templates, "Closed Line (Covered)", "General",
                "A line of attack where the defender's weapon placement prevents an " +
                        "attack to that particular line.", null);

        addTemplate(db, templates, "Off-Line", "General",
                "An offensive action directed to a target away from the body, or the " +
                        "relationship of combatants when their Vertical Center Lines are offset.",
                null);

        addTemplate(db, templates, "On-Line", "General",
                "An offensive action directed to a target on the body, or the relationship " +
                        "of combatants when their Vertical Center Lines and shoulders are lined up.",
                null);

        addTemplate(db, templates, "Partnering", "General",
                "A process in which two or more combatants work together to perform " +
                        "theatrical combat techniques safely and effectively.", null);


        // Footwork
        addTemplate(db, templates, "Advance", "Footwork",
                "Linear footwork carrying the body forward by moving the lead foot first, " +
                        "followed by the rear foot without crossing them.", null);

        addTemplate(db, templates, "Retreat", "Footwork",
                "Linear footwork carrying the body backward by moving the rear foot first, " +
                        "followed by the lead foot without crossing them.", null);

        addTemplate(db, templates, "Cross Step", "Footwork",
                "The moving foot crosses in front of the stationary foot.", null);

        addTemplate(db, templates, "Volte", "Footwork",
                "Circular footwork which removes the body from the line of attack by " +
                        "swinging one foot behind the other and turning the body.", null);

        addTemplate(db, templates, "Demi-Volte", "Footwork",
                "A Volte turning the hips 90 degrees in relation to the attack.",
                null);

        addTemplate(db, templates, "Grande Volte", "Footwork",
                "A Volte turning the hips 180 degrees in relation to the attack.",
                null);

        addTemplate(db, templates, "Lunge", "Footwork",
                "The extended leg position used to reach a partner on an attack. " +
                        "The leading leg extends in a long step while the back leg straightens" +
                        " and the back foot stays in place.", null);

        addTemplate(db, templates, "Thwart", "Footwork",
                "The same body action as a lunge, performed in conjunction " +
                        "with a defensive action. The movement takes the body " +
                        "off-line to avoid the incoming attack.",
                null);

        addTemplate(db, templates, "Reverse Lunge", "Footwork",
                "An extended leg position used to retreat from a partner. The back leg" +
                        " extends in a long step while the forward leg straightens and the " +
                        "forward foot remains in place.",
                null);

        addTemplate(db, templates, "Pass (Step)", "Footwork",
                "The placing of the moving foot ahead of or behind the stationary " +
                        "foot without crossing the centerline.", null);

        addTemplate(db, templates, "Pivot", "Footwork",
                "The adjustment of the hips, feet, and body to face a new direction.",
                null);

        addTemplate(db, templates, "Recover", "Footwork",
                "Carrying the body to an En Garde position from a lunge.",
                null);

        addTemplate(db, templates, "Recover Forward", "Footwork",
                "Returning to En Garde from a lunge by moving the rear foot.",
                null);

        addTemplate(db, templates, "Recover Back", "Footwork",
                "Returning to En Garde from a lunge by moving the front foot.",
                null);

        addTemplate(db, templates, "Slip Step", "Footwork",
                "The moving foot slips behind the stationary foot.", null);

        addTemplate(db, templates, "Traverse", "Footwork",
                "An advance or retreat in any direction. When moving right, the right " +
                        "foot leads; when moving left, the left foot leads.", null);

        // Blade actions
        addTemplate(db, templates, "Attack on the Blade", "Blade Action",
                "Actions used to remove or displace the opposing blade before an " +
                        "effective offensive action can be launched.", null);

        addTemplate(db, templates, "Glissade", "Blade Action",
                "An attack on the blade made by sliding down the opponent's blade while" +
                        " keeping it in constant contact.", null);

        addTemplate(db, templates, "Beat (Attack)", "Blade Action",
                "A sharp tap with the forte or middle part of one's blade against the " +
                        "middle or weak part of the opponent's blade to remove a threat, open a " +
                        "line for attack, or provoke a reaction.", null);

        addTemplate(db, templates, "Press", "Blade Action",
                "An attack on the blade that pushes the opposing blade aside, opening a" +
                        " line of attack.", null);

        addTemplate(db, templates, "Dispel", "Blade Action",
                "Similar to Press, with the intention of sending the opposing blade toward" +
                        " either side of the opponent.", null);

        addTemplate(db, templates, "Prise de Fer", "Blade Action",
                "Taking of the iron using the forte of the blade to move the foible of the" +
                        " opponent's blade.", null);

        addTemplate(db, templates, "Bind", "Blade Action",
                "Taking the opponent's blade from a high line to low line, or low line to" +
                        " high line, on the opposite side.", null);

        addTemplate(db, templates, "Croise", "Blade Action",
                "Taking the opponent's blade from a high line to low line, or low line to" +
                        " high line, on the same side.", null);

        addTemplate(db, templates, "Envelopment", "Blade Action",
                "Taking an opponent's blade in a full circle back to its original line.", null);

        addTemplate(db, templates, "Counter Attack", "Blade Action",
                "An attack made in response to an attack.", null);

        addTemplate(db, templates, "Cut", "Blade Action",
                "An attack made with the edge of the blade.", null);

        addTemplate(db, templates, "Doublé", "Blade Action",
                "An attack in any line that consists of two deceptions of parry in the " +
                        "same line, one after the other.", null);

        addTemplate(db, templates, "Disarm", "Blade Action",
                "An action of the blade or body that removes a weapon from the hand of " +
                        "one's partner.", null);

        addTemplate(db, templates, "Invitation", "Blade Action",
                "A position intended to lure an opponent in order to exploit an open " +
                        "line or deny a specific line of attack.", null);

        addTemplate(db, templates, "Coupé", "Blade Action",
                "A changement that takes the point of the aggressor's blade around the " +
                        "point of the opposing blade.", null);

        addTemplate(db, templates, "Disengage", "Blade Action",
                "Removing the weapon from contact with the partner's weapon by carrying " +
                        "the point around the pommel of the opposing blade.", null);

        addTemplate(db, templates, "Feint (Attack)", "Blade Action",
                "An attacking action made without intending to hit and designed to draw " +
                        "a reaction or parry from an opponent.", null);

        addTemplate(db, templates, "Moulinet", "Blade Action",
                "The action of spinning the blade in a circular fashion, either forward " +
                        "or backward, in a diagonal, vertical, or horizontal plane.", null);

        addTemplate(db, templates, "Inside Backward Moulinet", "Blade Action",
                "A Moulinet executed on the inside line, tip up first.", null);

        addTemplate(db, templates, "Inside Forward Moulinet", "Blade Action",
                "A Moulinet executed on the inside line, tip down first.", null);

        addTemplate(db, templates, "Outside Backward Moulinet", "Blade Action",
                "A Moulinet executed on the outside line of the body, tip up first.",
                null);

        addTemplate(db, templates, "Outside Forward Moulinet", "Blade Action",
                "A Moulinet executed on the outside line, tip down first.", null);

        addTemplate(db, templates, "Riposte", "Blade Action",
                "A return attack made by a defender immediately following a successful " +
                        "parry.", null);

        addTemplate(db, templates, "Balestra", "Attack",
                "Thrust one of the four main body marks or center mass.", null);

        // Additional defensive movements
        addTemplate(db, templates, "Beat (Parry)", "Defense",
                "Deflecting the incoming attack with a sharp striking motion.",
                null);

        addTemplate(db, templates, "Counter Parry (Circular Parry)", "Defense",
                "A defensive action that begins in one line, travels in a full circle, " +
                        "and returns to the line of the original parry.", null);

        addTemplate(db, templates, "Universal Parry", "Defense",
                "Similar to the Counter Parry, using a windmill motion in whichever " +
                        "direction pushes the opposing blade away from the defender.",
                null);

        addTemplate(db, templates, "Hanging Parry", "Defense",
                "A defensive action protecting a high line with the hilt high and the " +
                        "point down to deflect the attack.", null);

        addTemplate(db, templates, "Reinforced Parry", "Defense",
                "A parry that is given extra support from another source.",
                null);
    }

    private static void addTemplate(
            SupportSQLiteDatabase db,
            Map<String, Long> templates,
            String name,
            String category,
            String description,
            String usageNotes) {

        Cursor cursor = db.query(
                "SELECT templateId FROM movement_templates " +
                        "WHERE name = ? AND isCustom = 0 LIMIT 1",
                new Object[]{name}
        );

        if (cursor.moveToFirst()) {
            long existingId = cursor.getLong(0);
            templates.put(name, existingId);
            cursor.close();
            return;
        }

        cursor.close();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("category", category);
        values.put("description", description);
        values.put("requiresEdgeCheck", false);
        values.put("supportsOffHand", false);
        values.put("usageNotes", usageNotes);
        values.put("isCustom", false);

        long id = db.insert(
                "movement_templates",
                SQLiteDatabase.CONFLICT_IGNORE,
                values
        );

        if (id != -1) {
            templates.put(name, id);
        }
    }

    private static void addConnection(
            SupportSQLiteDatabase db,
            Map<String, Long> templates,
            String source,
            String response) {

        Long sourceId = templates.get(source);
        Long responseId = templates.get(response);

        if (sourceId == null || responseId == null ||
                sourceId == -1 || responseId == -1) {
            return;
        }

        Cursor cursor = db.query(
                "SELECT 1 FROM movement_connections " +
                        "WHERE sourceTemplateId = ? " +
                        "AND responseTemplateId = ? " +
                        "AND connectionType = ? LIMIT 1",
                new Object[]{sourceId, responseId, "Response"}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        if (exists) {
            return;
        }

        ContentValues values = new ContentValues();
        values.put("sourceTemplateId", sourceId);
        values.put("responseTemplateId", responseId);
        values.put("connectionType", "Response");

        db.insert(
                "movement_connections",
                SQLiteDatabase.CONFLICT_IGNORE,
                values
        );
    }
}