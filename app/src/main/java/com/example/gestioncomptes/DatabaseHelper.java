
package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "gestion_comptes.db";
    private static final int DATABASE_VERSION = 4;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // =========================================================
    // CREATION DES TABLES
    // =========================================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_USERS_TABLE = "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "prenom TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL" +
                ")";

        db.execSQL(CREATE_USERS_TABLE);

        createSubjectsTable(db);
        createTasksTable(db);
    }

    // Création de la table subjects
    private void createSubjectsTable(SQLiteDatabase db) {

        String CREATE_SUBJECTS_TABLE = "CREATE TABLE IF NOT EXISTS subjects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "code TEXT NOT NULL, " +
                "teacher TEXT, " +
                "description TEXT, " +
                "user_id INTEGER NOT NULL, " +
                "is_archived INTEGER NOT NULL DEFAULT 0" +
                ")";

        db.execSQL(CREATE_SUBJECTS_TABLE);
    }

    // Création de la table tasks
    private void createTasksTable(SQLiteDatabase db) {

        String CREATE_TASKS_TABLE = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "due_date TEXT, " +
                "priority TEXT, " +
                "status TEXT, " +
                "subject_id INTEGER NOT NULL, " +
                "user_id INTEGER NOT NULL, " +
                "is_archived INTEGER NOT NULL DEFAULT 0" +
                ")";

        db.execSQL(CREATE_TASKS_TABLE);
    }

    // =========================================================
    // MISE A JOUR DE LA BASE DE DONNEES
    // =========================================================

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        if (oldVersion < 2) {
            createSubjectsTable(db);
        }

        if (oldVersion < 3) {
            createTasksTable(db);
        }

        if (oldVersion < 4) {

            db.execSQL(
                    "ALTER TABLE subjects ADD COLUMN " +
                            "is_archived INTEGER NOT NULL DEFAULT 0"
            );

            db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN " +
                            "is_archived INTEGER NOT NULL DEFAULT 0"
            );
        }
    }

    // =========================================================
    // GESTION DES UTILISATEURS
    // =========================================================

    // Ajouter un utilisateur
    public boolean ajouterUtilisateur(String nom,
                                      String prenom,
                                      String email,
                                      String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        String passwordHash = BCrypt.hashpw(
                password,
                BCrypt.gensalt(10)
        );

        ContentValues values = new ContentValues();

        values.put("nom", nom);
        values.put("prenom", prenom);
        values.put("email", email);
        values.put("password", passwordHash);

        long resultat = db.insert("users", null, values);

        return resultat != -1;
    }

    // Vérifier si un email existe
    public boolean emailExiste(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"id"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null
        );

        boolean existe = cursor.moveToFirst();

        cursor.close();

        return existe;
    }

    // Vérifier la connexion
    public boolean verifierConnexion(String email,
                                     String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"password"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null
        );

        boolean valide = false;

        if (cursor.moveToFirst()) {

            String passwordHash = cursor.getString(0);

            valide = BCrypt.checkpw(password, passwordHash);
        }

        cursor.close();

        return valide;
    }

    // Récupérer l'identifiant d'un utilisateur à partir de son email
    public int getUserId(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"id"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null
        );

        int userId = -1;

        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();

        return userId;
    }

    // =========================================================
    // GESTION DES MATIERES
    // =========================================================

    // Ajouter une matière
    public boolean ajouterMatiere(Subject subject) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", subject.getName());
        values.put("code", subject.getCode());
        values.put("teacher", subject.getTeacher());
        values.put("description", subject.getDescription());
        values.put("user_id", subject.getUserId());
        values.put("is_archived", 0);

        long resultat = db.insert("subjects", null, values);

        return resultat != -1;
    }

    // Récupérer les matières actives d'un utilisateur
    public ArrayList<Subject> getSubjectsByUserId(int userId) {

        ArrayList<Subject> subjects = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "subjects",
                new String[]{
                        "id",
                        "name",
                        "code",
                        "teacher",
                        "description",
                        "user_id"
                },
                "user_id = ? AND is_archived = 0",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "name ASC"
        );

        while (cursor.moveToNext()) {

            Subject subject = new Subject(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("code")),
                    cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            );

            subjects.add(subject);
        }

        cursor.close();

        return subjects;
    }

    // Récupérer les matières archivées d'un utilisateur
    public ArrayList<Subject> getArchivedSubjectsByUserId(int userId) {

        ArrayList<Subject> subjects = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "subjects",
                new String[]{
                        "id",
                        "name",
                        "code",
                        "teacher",
                        "description",
                        "user_id"
                },
                "user_id = ? AND is_archived = 1",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "name ASC"
        );

        while (cursor.moveToNext()) {

            Subject subject = new Subject(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("code")),
                    cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            );

            subjects.add(subject);
        }

        cursor.close();

        return subjects;
    }

    // Récupérer une matière appartenant à un utilisateur
    public Subject getSubjectByIdAndUserId(int subjectId,
                                           int userId) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "subjects",
                new String[]{
                        "id",
                        "name",
                        "code",
                        "teacher",
                        "description",
                        "user_id"
                },
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(subjectId),
                        String.valueOf(userId)
                },
                null,
                null,
                null
        );

        Subject subject = null;

        if (cursor.moveToFirst()) {

            subject = new Subject(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("code")),
                    cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            );
        }

        cursor.close();

        return subject;
    }

    // Modifier une matière
    public boolean modifierMatiere(Subject subject) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", subject.getName());
        values.put("code", subject.getCode());
        values.put("teacher", subject.getTeacher());
        values.put("description", subject.getDescription());

        int resultat = db.update(
                "subjects",
                values,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(subject.getId()),
                        String.valueOf(subject.getUserId())
                }
        );

        return resultat > 0;
    }

    // Archiver une matière
    public boolean archiverMatiere(int subjectId,
                                   int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_archived", 1);

        int resultat = db.update(
                "subjects",
                values,
                "id = ? AND user_id = ? AND is_archived = 0",
                new String[]{
                        String.valueOf(subjectId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }

    // Restaurer une matière
    public boolean restaurerMatiere(int subjectId,
                                    int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_archived", 0);

        int resultat = db.update(
                "subjects",
                values,
                "id = ? AND user_id = ? AND is_archived = 1",
                new String[]{
                        String.valueOf(subjectId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }

    // Ancienne méthode de suppression définitive
    public boolean supprimerMatiere(int subjectId,
                                    int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int resultat = db.delete(
                "subjects",
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(subjectId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }

    // =========================================================
    // GESTION DES TACHES
    // =========================================================

    // Ajouter une tâche
    public boolean ajouterTache(Task task) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("due_date", task.getDueDate());
        values.put("priority", task.getPriority());
        values.put("status", task.getStatus());
        values.put("subject_id", task.getSubjectId());
        values.put("user_id", task.getUserId());
        values.put("is_archived", 0);

        long resultat = db.insert("tasks", null, values);

        return resultat != -1;
    }

    // Récupérer les tâches actives d'un utilisateur
    // La matière associée doit également être active
    public ArrayList<Task> getTasksByUserId(int userId) {

        ArrayList<Task> tasks = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "tasks",
                new String[]{
                        "id",
                        "title",
                        "description",
                        "due_date",
                        "priority",
                        "status",
                        "subject_id",
                        "user_id"
                },
                "user_id = ? AND is_archived = 0 " +
                        "AND subject_id IN (" +
                        "SELECT id FROM subjects " +
                        "WHERE user_id = ? AND is_archived = 0)",
                new String[]{
                        String.valueOf(userId),
                        String.valueOf(userId)
                },
                null,
                null,
                "due_date ASC"
        );

        while (cursor.moveToNext()) {

            Task task = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("priority")),
                    cursor.getString(cursor.getColumnIndexOrThrow("status")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("subject_id")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            );

            tasks.add(task);
        }

        cursor.close();

        return tasks;
    }

    // Récupérer les tâches archivées individuellement
    // ou appartenant à une matière archivée
    public ArrayList<Task> getArchivedTasksByUserId(int userId) {

        ArrayList<Task> tasks = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "tasks",
                new String[]{
                        "id",
                        "title",
                        "description",
                        "due_date",
                        "priority",
                        "status",
                        "subject_id",
                        "user_id"
                },
                "user_id = ? AND (" +
                        "is_archived = 1 OR " +
                        "subject_id IN (" +
                        "SELECT id FROM subjects " +
                        "WHERE user_id = ? AND is_archived = 1" +
                        "))",
                new String[]{
                        String.valueOf(userId),
                        String.valueOf(userId)
                },
                null,
                null,
                "due_date ASC"
        );

        while (cursor.moveToNext()) {

            Task task = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("priority")),
                    cursor.getString(cursor.getColumnIndexOrThrow("status")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("subject_id")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            );

            tasks.add(task);
        }

        cursor.close();

        return tasks;
    }

    // Récupérer une tâche appartenant à un utilisateur
    public Task getTaskByIdAndUserId(int taskId,
                                     int userId) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                "tasks",
                new String[]{
                        "id",
                        "title",
                        "description",
                        "due_date",
                        "priority",
                        "status",
                        "subject_id",
                        "user_id"
                },
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                },
                null,
                null,
                null
        );

        Task task = null;

        if (cursor.moveToFirst()) {

            task = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("priority")),
                    cursor.getString(cursor.getColumnIndexOrThrow("status")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("subject_id")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            );
        }

        cursor.close();

        return task;
    }

    // Modifier une tâche
    public boolean modifierTache(Task task) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("due_date", task.getDueDate());
        values.put("priority", task.getPriority());
        values.put("status", task.getStatus());
        values.put("subject_id", task.getSubjectId());

        int resultat = db.update(
                "tasks",
                values,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(task.getId()),
                        String.valueOf(task.getUserId())
                }
        );

        return resultat > 0;
    }

    // Modifier le statut d'une tâche
    public boolean modifierStatutTache(int taskId,
                                       int userId,
                                       String nouveauStatut) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("status", nouveauStatut);

        int resultat = db.update(
                "tasks",
                values,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }

    // Archiver une tâche individuellement
    public boolean archiverTache(int taskId,
                                 int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_archived", 1);

        int resultat = db.update(
                "tasks",
                values,
                "id = ? AND user_id = ? AND is_archived = 0",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }

    // Restaurer une tâche
    public boolean restaurerTache(int taskId,
                                  int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("is_archived", 0);

        int resultat = db.update(
                "tasks",
                values,
                "id = ? AND user_id = ? AND is_archived = 1",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }

    // Ancienne méthode de suppression définitive
    public boolean supprimerTache(int taskId,
                                  int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int resultat = db.delete(
                "tasks",
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                }
        );

        return resultat > 0;
    }
}
