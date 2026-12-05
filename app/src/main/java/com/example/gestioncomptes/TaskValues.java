package com.example.gestioncomptes;

import android.content.Context;

import java.text.Normalizer;
import java.util.Locale;

public final class TaskValues {
    public static final String PRIORITY_LOW = "Low";
    public static final String PRIORITY_MEDIUM = "Medium";
    public static final String PRIORITY_HIGH = "High";

    public static final String STATUS_TODO = "To do";
    public static final String STATUS_IN_PROGRESS = "In progress";
    public static final String STATUS_COMPLETED = "Completed";

    private TaskValues() { }

    public static String priorityForStorage(String value) {
        String key = normalize(value);
        if (key.equals("low") || key.equals("faible")) return PRIORITY_LOW;
        if (key.equals("medium") || key.equals("moyen") || key.equals("moyenne")) {
            return PRIORITY_MEDIUM;
        }
        if (key.equals("high") || key.equals("eleve") || key.equals("elevee")) {
            return PRIORITY_HIGH;
        }
        return PRIORITY_LOW;
    }

    public static String statusForStorage(String value) {
        String key = normalize(value);
        if (key.equals("to do") || key.equals("todo") || key.equals("a faire")) {
            return STATUS_TODO;
        }
        if (key.equals("in progress") || key.equals("inprogress") || key.equals("en cours")) {
            return STATUS_IN_PROGRESS;
        }
        if (key.equals("completed") || key.equals("complete")
                || key.equals("terminee") || key.equals("done")) {
            return STATUS_COMPLETED;
        }
        return STATUS_TODO;
    }

    public static String priorityForDisplay(Context context, String value) {
        String stored = priorityForStorage(value);
        if (PRIORITY_MEDIUM.equals(stored)) return context.getString(R.string.priority_medium);
        if (PRIORITY_HIGH.equals(stored)) return context.getString(R.string.priority_high);
        return context.getString(R.string.priority_low);
    }

    public static String statusForDisplay(Context context, String value) {
        String stored = statusForStorage(value);
        if (STATUS_IN_PROGRESS.equals(stored)) return context.getString(R.string.status_in_progress);
        if (STATUS_COMPLETED.equals(stored)) return context.getString(R.string.status_completed);
        return context.getString(R.string.status_todo);
    }

    public static int statusOrder(String value) {
        String stored = statusForStorage(value);
        if (STATUS_TODO.equals(stored)) return 0;
        if (STATUS_IN_PROGRESS.equals(stored)) return 1;
        return 2;
    }

    private static String normalize(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}
