package com.example.gestioncomptes;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class CreationActivitiesInstrumentedTest {

    private static final int TEST_USER_ID = 870031;
    private static final String VALID_DATE = "2099-12-12";

    private Instrumentation instrumentation;
    private Context targetContext;
    private DatabaseHelper databaseHelper;

    @Before
    public void setUp() {
        instrumentation = InstrumentationRegistry.getInstrumentation();
        targetContext = instrumentation.getTargetContext();
        databaseHelper = new DatabaseHelper(targetContext);
        nettoyerDonneesTest();
    }

    @After
    public void tearDown() {
        nettoyerDonneesTest();
        databaseHelper.close();
    }

    @Test
    public void subjectCreationRejectsBlankNameAndCode() {
        AddSubjectActivity activity = ouvrirCreationMatiere();
        try {
            saisir(activity, R.id.etSubjectName, "   ");
            saisir(activity, R.id.etSubjectCode, "MAT101");
            cliquer(activity, R.id.btnSaveSubject);
            assertTrue(databaseHelper.getSubjectsByUserId(TEST_USER_ID).isEmpty());

            saisir(activity, R.id.etSubjectName, "Mathématiques");
            saisir(activity, R.id.etSubjectCode, "   ");
            cliquer(activity, R.id.btnSaveSubject);
            assertTrue(databaseHelper.getSubjectsByUserId(TEST_USER_ID).isEmpty());
        } finally {
            fermer(activity);
        }
    }

    @Test
    public void subjectCreationSavesValidSubjectAndRejectsDuplicateCode() {
        AddSubjectActivity firstActivity = ouvrirCreationMatiere();
        try {
            saisir(firstActivity, R.id.etSubjectName, "Mathématiques");
            saisir(firstActivity, R.id.etSubjectCode, "MAT101");
            cliquer(firstActivity, R.id.btnSaveSubject);
        } finally {
            fermer(firstActivity);
        }

        ArrayList<Subject> subjects = databaseHelper.getSubjectsByUserId(TEST_USER_ID);
        assertEquals(1, subjects.size());
        assertEquals("Mathématiques", subjects.get(0).getName());

        AddSubjectActivity duplicateActivity = ouvrirCreationMatiere();
        try {
            saisir(duplicateActivity, R.id.etSubjectName, "Algèbre");
            saisir(duplicateActivity, R.id.etSubjectCode, "mat101");
            cliquer(duplicateActivity, R.id.btnSaveSubject);
        } finally {
            fermer(duplicateActivity);
        }

        assertEquals(1, databaseHelper.getSubjectsByUserId(TEST_USER_ID).size());
    }

    @Test
    public void subjectInsertReturnsFalseWhenDatabaseConstraintRejectsRow() {
        Subject invalidSubject = new Subject(
                null, "MAT-DB-FAIL", "", "", TEST_USER_ID
        );

        assertFalse(databaseHelper.ajouterMatiere(invalidSubject));
        assertTrue(databaseHelper.getSubjectsByUserId(TEST_USER_ID).isEmpty());
    }

    @Test
    public void taskCreationRejectsBlankTitleAndInvalidPrefilledDate() {
        ajouterMatiereTest();

        AddTaskActivity activity = ouvrirCreationTache("2099-02-30");
        try {
            saisir(activity, R.id.etTitle, "   ");
            cliquer(activity, R.id.btnSave);
            assertTrue(databaseHelper.getTasksByUserId(TEST_USER_ID).isEmpty());

            saisir(activity, R.id.etTitle, "Réviser Java");
            cliquer(activity, R.id.btnSave);
            assertTrue(databaseHelper.getTasksByUserId(TEST_USER_ID).isEmpty());
        } finally {
            fermer(activity);
        }
    }

    @Test
    public void taskCreationStoresValidTaskWithSelectedSubject() {
        Subject subject = ajouterMatiereTest();

        AddTaskActivity activity = ouvrirCreationTache(VALID_DATE);
        try {
            saisir(activity, R.id.etTitle, "Réviser Java");
            saisir(activity, R.id.etDescription, "Préparer le contrôle");
            cliquer(activity, R.id.btnSave);
        } finally {
            fermer(activity);
        }

        ArrayList<Task> tasks = databaseHelper.getTasksByUserId(TEST_USER_ID);
        assertEquals(1, tasks.size());
        Task task = tasks.get(0);
        assertEquals("Réviser Java", task.getTitle());
        assertEquals(VALID_DATE, task.getDueDate());
        assertEquals(subject.getId(), task.getSubjectId());
        assertEquals(TaskValues.PRIORITY_LOW, task.getPriority());
        assertEquals(TaskValues.STATUS_TODO, task.getStatus());
    }

    @Test
    public void taskInsertReturnsFalseWhenDatabaseConstraintRejectsRow() {
        Subject subject = ajouterMatiereTest();
        Task invalidTask = new Task(
                0, null, "", VALID_DATE,
                TaskValues.PRIORITY_LOW, TaskValues.STATUS_TODO,
                subject.getId(), TEST_USER_ID
        );

        assertFalse(databaseHelper.ajouterTache(invalidTask));
        assertTrue(databaseHelper.getTasksByUserId(TEST_USER_ID).isEmpty());
    }

    private Subject ajouterMatiereTest() {
        Subject subject = new Subject(
                "Matière test", "TEST-" + TEST_USER_ID, "", "", TEST_USER_ID
        );
        assertTrue(databaseHelper.ajouterMatiere(subject));
        ArrayList<Subject> subjects = databaseHelper.getSubjectsByUserId(TEST_USER_ID);
        assertEquals(1, subjects.size());
        return subjects.get(0);
    }

    private AddSubjectActivity ouvrirCreationMatiere() {
        Intent intent = new Intent(targetContext, AddSubjectActivity.class);
        intent.putExtra(AddSubjectActivity.EXTRA_USER_ID, TEST_USER_ID);
        return (AddSubjectActivity) ouvrirActivite(intent);
    }

    private AddTaskActivity ouvrirCreationTache(String dueDate) {
        Intent intent = new Intent(targetContext, AddTaskActivity.class);
        intent.putExtra("USER_ID", TEST_USER_ID);
        intent.putExtra(AddTaskActivity.EXTRA_DUE_DATE, dueDate);
        return (AddTaskActivity) ouvrirActivite(intent);
    }

    private Activity ouvrirActivite(Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = instrumentation.startActivitySync(intent);
        instrumentation.waitForIdleSync();
        return activity;
    }

    private void saisir(Activity activity, int viewId, String value) {
        instrumentation.runOnMainSync(() ->
                ((EditText) activity.findViewById(viewId)).setText(value)
        );
        instrumentation.waitForIdleSync();
    }

    private void cliquer(Activity activity, int viewId) {
        instrumentation.runOnMainSync(() ->
                ((Button) activity.findViewById(viewId)).performClick()
        );
        instrumentation.waitForIdleSync();
    }

    private void fermer(Activity activity) {
        instrumentation.runOnMainSync(activity::finish);
        instrumentation.waitForIdleSync();
    }

    private void nettoyerDonneesTest() {
        for (Task task : databaseHelper.getTasksByUserId(TEST_USER_ID)) {
            databaseHelper.supprimerTache(task.getId(), TEST_USER_ID);
        }
        for (Task task : databaseHelper.getArchivedTasksByUserId(TEST_USER_ID)) {
            databaseHelper.supprimerTache(task.getId(), TEST_USER_ID);
        }
        for (Subject subject : databaseHelper.getSubjectsByUserId(TEST_USER_ID)) {
            databaseHelper.supprimerMatiere(subject.getId(), TEST_USER_ID);
        }
        for (Subject subject : databaseHelper.getArchivedSubjectsByUserId(TEST_USER_ID)) {
            databaseHelper.supprimerMatiere(subject.getId(), TEST_USER_ID);
        }
    }
}
