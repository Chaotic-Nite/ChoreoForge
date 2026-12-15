package com.example.choreoforge.scene;

import com.example.choreoforge.database.Combatant;

import org.junit.Test;

import static org.junit.Assert.*;

public class ActionEntryDataTest {

    @Test
    public void fieldsDefaultToExpectedValues() {
        ActionEntryData data = new ActionEntryData();

        assertNull(data.aggressor);
        assertNull(data.actionName);
        assertNull(data.aggressorNotes);

        assertNotNull(data.responses);

        assertTrue(data.responses.isEmpty());
    }

    @Test
    public void fieldsCanBeAssigned() {
        ActionEntryData data = new ActionEntryData();
        Combatant aggressor = null;

        data.aggressor = aggressor;
        data.actionName = "CFTEST_Cut 1";
        data.aggressorNotes = "CFTEST_Test notes";

        assertSame(aggressor, data.aggressor);

        assertEquals("CFTEST_Cut 1", data.actionName);
        assertEquals("CFTEST_Test notes", data.aggressorNotes);
    }

    @Test
    public void defenderResponseConstructorAssignsAllFields() {
        Combatant defender = null;

        ActionEntryData.DefenderResponse response = new ActionEntryData.DefenderResponse(defender,
                "CFTEST_Parry 1", "CFTEST_Response notes", 42);

        assertSame(null, response.defender);

        assertEquals("CFTEST_Parry 1", response.responseName);
        assertEquals("CFTEST_Response notes", response.notes);
        assertEquals(Integer.valueOf(42), response.templateId);
    }

    @Test
    public void defenderResponseAllowsNullValues() {
        ActionEntryData.DefenderResponse response = new ActionEntryData.DefenderResponse(null,
                null, null, null);

        assertNull(response.defender);
        assertNull(response.responseName);
        assertNull(response.notes);
        assertNull(response.templateId);
    }

    @Test
    public void responsesCanBeAddedAndRetrieved() {
        ActionEntryData data = new ActionEntryData();

        ActionEntryData.DefenderResponse first = new ActionEntryData.DefenderResponse(null,
                "CFTEST_Parry 1", null, 1);
        ActionEntryData.DefenderResponse second = new ActionEntryData.DefenderResponse(null,
                "CFTEST_Dodge", "CFTEST_Move offline", 2);

        data.responses.add(first);
        data.responses.add(second);

        assertEquals(2, data.responses.size());

        assertSame(first, data.responses.get(0));
        assertSame(second, data.responses.get(1));
    }

    @Test
    public void eachInstanceHasItsOwnResponseList() {
        ActionEntryData first = new ActionEntryData();
        ActionEntryData second = new ActionEntryData();

        first.responses.add(new ActionEntryData.DefenderResponse(null,
                "CFTEST_Parry 1", null, 1));

        assertEquals(1, first.responses.size());

        assertTrue(second.responses.isEmpty());
    }
}