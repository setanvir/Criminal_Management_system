package com.crimemanagement.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Small, beginner-readable date type used by the serialized records.
 * It stores day, month and year separately; it does not depend on LocalDate.
 */
public class Date implements Serializable, Comparable<Date> {
    private static final long serialVersionUID = 1L;

    private int day;
    private int month;
    private int year;

    public Date(int day, int month, int year) {
        if (!isValid(day, month, year)) {
            throw new IllegalArgumentException("Invalid date: " + day + "-" + month + "-" + year);
        }
        this.day = day;
        this.month = month;
        this.year = year;
    }

    public static boolean isValid(int day, int month, int year) {
        if (year < 1900 || year > 2100 || month < 1 || month > 12) {
            return false;
        }
        int maxDay = 31;
        if (month == 4 || month == 6 || month == 9 || month == 11) {
            maxDay = 30;
        } else if (month == 2) {
            boolean leap = (year % 400 == 0) || (year % 4 == 0 && year % 100 != 0);
            maxDay = leap ? 29 : 28;
        }
        return day >= 1 && day <= maxDay;
    }

    public static Date today() {
        java.time.LocalDate now = java.time.LocalDate.now();
        return new Date(now.getDayOfMonth(), now.getMonthValue(), now.getYear());
    }

    public static Date parse(String text) {
        String[] parts = text.trim().split("-");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Date must use DD-MM-YYYY");
        }
        return new Date(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    public int getDay() { return day; }
    public int getMonth() { return month; }
    public int getYear() { return year; }

    @Override
    public String toString() {
        return String.format("%02d-%02d-%04d", day, month, year);
    }

    @Override
    public int compareTo(Date other) {
        int result = Integer.compare(year, other.year);
        if (result == 0) result = Integer.compare(month, other.month);
        if (result == 0) result = Integer.compare(day, other.day);
        return result;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Date)) return false;
        Date date = (Date) object;
        return day == date.day && month == date.month && year == date.year;
    }

    @Override
    public int hashCode() {
        return Objects.hash(day, month, year);
    }
}
