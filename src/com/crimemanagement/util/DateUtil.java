package com.crimemanagement.util;

import com.crimemanagement.model.Date;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DateUtil {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateUtil() {}

    public static LocalDate toLocalDate(Date date) {
        return date == null ? null : LocalDate.of(date.getYear(), date.getMonth(), date.getDay());
    }

    public static Date fromLocalDate(LocalDate date) {
        return date == null ? null : new Date(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    public static String format(Date date) {
        return date == null ? "—" : toLocalDate(date).format(DISPLAY);
    }
}
