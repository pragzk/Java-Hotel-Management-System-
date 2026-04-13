package util;

import java.time.LocalDate;

/**
 * Utility class for common validation methods.
 */
public class ValidationUtils {

    // Private constructor to prevent instantiation
    private ValidationUtils() {}

    /**
     * Checks if a string is not null and not empty.
     * @param s The string to check
     * @return true if string is not empty
     */
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    /**
     * Checks if a string can be parsed as a positive double.
     * @param s The string to check
     * @return true if valid positive double
     */
    public static boolean isPositiveDouble(String s) {
        try {
            return Double.parseDouble(s) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a date b is strictly after date a.
     * @param a The first date
     * @param b The second date to check if it's after the first one
     * @return true if b is after a
     */
    public static boolean isDateAfter(LocalDate a, LocalDate b) {
        if (a == null || b == null) return false;
        return b.isAfter(a);
    }

    /**
     * Checks if a string is a valid room ID (alphanumeric and dashes only).
     * @param s The string to check
     * @return true if valid format
     */
    public static boolean isValidRoomId(String s) {
        return isNotEmpty(s) && s.matches("[A-Za-z0-9\\-]+");
    }
}
