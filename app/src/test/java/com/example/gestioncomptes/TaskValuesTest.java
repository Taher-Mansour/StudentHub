package com.example.gestioncomptes;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TaskValuesTest {

    @Test
    public void convertsFrenchAndEnglishPrioritiesToStoredValues() {
        assertEquals(TaskValues.PRIORITY_LOW, TaskValues.priorityForStorage("Faible"));
        assertEquals(TaskValues.PRIORITY_MEDIUM, TaskValues.priorityForStorage("Moyenne"));
        assertEquals(TaskValues.PRIORITY_HIGH, TaskValues.priorityForStorage("Élevée"));
        assertEquals(TaskValues.PRIORITY_HIGH, TaskValues.priorityForStorage(" HIGH "));
    }

    @Test
    public void unknownOrMissingPriorityUsesExistingDefault() {
        assertEquals(TaskValues.PRIORITY_LOW, TaskValues.priorityForStorage("urgent"));
        assertEquals(TaskValues.PRIORITY_LOW, TaskValues.priorityForStorage(null));
    }

    @Test
    public void convertsFrenchAndEnglishStatusesToStoredValues() {
        assertEquals(TaskValues.STATUS_TODO, TaskValues.statusForStorage("À faire"));
        assertEquals(TaskValues.STATUS_IN_PROGRESS, TaskValues.statusForStorage("En cours"));
        assertEquals(TaskValues.STATUS_COMPLETED, TaskValues.statusForStorage("Terminée"));
        assertEquals(TaskValues.STATUS_COMPLETED, TaskValues.statusForStorage(" completed "));
    }

    @Test
    public void unknownOrMissingStatusUsesExistingDefault() {
        assertEquals(TaskValues.STATUS_TODO, TaskValues.statusForStorage("blocked"));
        assertEquals(TaskValues.STATUS_TODO, TaskValues.statusForStorage(null));
    }

    @Test
    public void statusOrderMatchesExistingWorkflow() {
        assertEquals(0, TaskValues.statusOrder("À faire"));
        assertEquals(1, TaskValues.statusOrder("En cours"));
        assertEquals(2, TaskValues.statusOrder("Terminée"));
    }
}
