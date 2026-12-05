package com.example.gestioncomptes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Calendar;

public class MonthlyCalendarUtilsTest {

    @Test
    public void everyMonthHasCompleteMondayToSundayWeeks() {
        for (int year = 2018; year <= 2030; year++) {
            for (int month = 1; month <= 12; month++) {
                ArrayList<Calendar> dates = MonthlyCalendarUtils.getMonthGridDays(year, month);
                assertTrue(dates.size() == 28 || dates.size() == 35 || dates.size() == 42);
                assertEquals(Calendar.MONDAY, dates.get(0).get(Calendar.DAY_OF_WEEK));
                assertEquals(Calendar.SUNDAY, dates.get(dates.size() - 1).get(Calendar.DAY_OF_WEEK));

                boolean[] foundDays = new boolean[Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH) + 1];
                Calendar monthCalendar = Calendar.getInstance();
                monthCalendar.clear();
                monthCalendar.set(year, month - 1, 1);
                foundDays = new boolean[monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH) + 1];
                for (Calendar date : dates) {
                    if (date.get(Calendar.YEAR) == year
                            && date.get(Calendar.MONTH) == month - 1) {
                        foundDays[date.get(Calendar.DAY_OF_MONTH)] = true;
                    }
                }
                for (int day = 1; day < foundDays.length; day++) {
                    assertTrue("Missing " + year + "-" + month + "-" + day, foundDays[day]);
                }
            }
        }
    }

    @Test
    public void february2021UsesFourRows() {
        ArrayList<Calendar> dates = MonthlyCalendarUtils.getMonthGridDays(2021, 2);
        assertEquals(28, dates.size());
        assertDate(dates.get(0), 2021, Calendar.FEBRUARY, 1);
        assertDate(dates.get(27), 2021, Calendar.FEBRUARY, 28);
    }

    @Test
    public void leapFebruaryIncludesFebruary29() {
        ArrayList<Calendar> dates = MonthlyCalendarUtils.getMonthGridDays(2024, 2);
        assertEquals(35, dates.size());
        boolean containsLeapDay = false;
        for (Calendar date : dates) {
            if (date.get(Calendar.YEAR) == 2024
                    && date.get(Calendar.MONTH) == Calendar.FEBRUARY
                    && date.get(Calendar.DAY_OF_MONTH) == 29) {
                containsLeapDay = true;
            }
        }
        assertTrue(containsLeapDay);
    }

    @Test
    public void januaryGridIncludesAdjacentYearDays() {
        ArrayList<Calendar> dates = MonthlyCalendarUtils.getMonthGridDays(2025, 1);
        assertDate(dates.get(0), 2024, Calendar.DECEMBER, 30);
        assertDate(dates.get(dates.size() - 1), 2025, Calendar.FEBRUARY, 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMonthOutsideOneToTwelve() {
        MonthlyCalendarUtils.getMonthGridDays(2025, 13);
    }

    private void assertDate(Calendar actual, int year, int month, int day) {
        assertEquals(year, actual.get(Calendar.YEAR));
        assertEquals(month, actual.get(Calendar.MONTH));
        assertEquals(day, actual.get(Calendar.DAY_OF_MONTH));
    }
}
