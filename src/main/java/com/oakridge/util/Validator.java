package com.oakridge.util;

import com.oakridge.exception.ValidationException;

public class Validator {
    public static void requireNonNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    public static void requireNonBlank(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    public static void requireLength(String str, int min, int max, String fieldName) {
        requireNonBlank(str, fieldName);
        if (str.length() < min || str.length() > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + " characters");
        }
    }

    public static void requireRange(Number num, double min, double max, String fieldName) {
        requireNonNull(num, fieldName);
        double val = num.doubleValue();
        if (val < min || val > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max);
        }
    }

    public static void requireEmail(String email) {
        requireNonBlank(email, "email");
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("Invalid email format");
        }
    }

    public static <E extends Enum<E>> void requireEnum(String value, Class<E> enumClass) {
        requireNonBlank(value, enumClass.getSimpleName());
        try {
            Enum.valueOf(enumClass, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid " + enumClass.getSimpleName() + ": " + value);
        }
    }
}