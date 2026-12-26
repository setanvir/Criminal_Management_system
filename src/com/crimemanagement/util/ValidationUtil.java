package com.crimemanagement.util;

public final class ValidationUtil {
    private ValidationUtil() {}

    public static String required(String value, String label) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return result;
    }

    public static int age(String value) {
        final int age;
        try {
            age = Integer.parseInt(required(value, "Age"));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Age must be a whole number.");
        }
        if (age < 1 || age > 150) {
            throw new IllegalArgumentException("Age must be between 1 and 150.");
        }
        return age;
    }
}
