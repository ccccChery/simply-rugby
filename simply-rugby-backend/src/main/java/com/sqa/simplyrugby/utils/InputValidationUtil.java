package com.sqa.simplyrugby.utils;

import java.util.regex.Pattern;

public final class InputValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern SRU_NUMBER_PATTERN = Pattern.compile("^[A-Za-z0-9-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?=.*\\d)[0-9+()\\-\\s]+$");
    private static final Pattern POSTCODE_PATTERN = Pattern.compile("^[A-Za-z0-9\\-\\s]+$");

    private InputValidationUtil() {
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isValidEmail(String value) {
        return matchesRequired(value, EMAIL_PATTERN);
    }

    public static boolean isValidSruNumber(String value) {
        return matchesRequired(value, SRU_NUMBER_PATTERN);
    }

    public static boolean isValidPhone(String value, boolean required) {
        return matches(value, PHONE_PATTERN, required);
    }

    public static boolean isValidPostcode(String value) {
        return matchesRequired(value, POSTCODE_PATTERN);
    }

    public static boolean hasWhitespace(String value) {
        if (value == null) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidPassword(String value, boolean required) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return !required;
        }
        return !hasWhitespace(normalized) && normalized.length() >= 6;
    }

    private static boolean matchesRequired(String value, Pattern pattern) {
        return matches(value, pattern, true);
    }

    private static boolean matches(String value, Pattern pattern, boolean required) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return !required;
        }
        return pattern.matcher(normalized).matches();
    }
}
