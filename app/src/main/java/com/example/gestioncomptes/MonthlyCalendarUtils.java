package com.example.gestioncomptes;

import java.util.ArrayList;
import java.util.Calendar;

public final class MonthlyCalendarUtils {
    private MonthlyCalendarUtils() { }

    /** Returns every visible date from the Monday before the month through its final Sunday. */
    public static ArrayList<Calendar> getMonthGridDays(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("month must be between 1 and 12");
        }

        Calendar firstOfMonth = Calendar.getInstance();
        firstOfMonth.clear();
        firstOfMonth.setLenient(false);
        firstOfMonth.set(year, month - 1, 1, 0, 0, 0);
        firstOfMonth.getTimeInMillis();

        int offsetFromMonday = (firstOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
        int rowCount = (offsetFromMonday + daysInMonth + 6) / 7;

        Calendar firstCell = (Calendar) firstOfMonth.clone();
        firstCell.add(Calendar.DAY_OF_MONTH, -offsetFromMonday);

        ArrayList<Calendar> dates = new ArrayList<>(rowCount * 7);
        Calendar cellDate = (Calendar) firstCell.clone();
        for (int i = 0; i < rowCount * 7; i++) {
            dates.add((Calendar) cellDate.clone());
            cellDate.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }
}
