package com.dypatil.bfhl.util;

import com.dypatil.bfhl.constants.AppConstants;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Stateless utility for classifying and transforming individual input tokens.
 * All methods are pure functions with no side effects.
 *
 * <p>Compiled {@link Pattern} instances are held as static finals to avoid
 * recompilation on every call — critical for 100k-element payloads.</p>
 */
public final class InputClassifier {

    private static final Pattern PURE_NUMBER_PATTERN      = Pattern.compile(AppConstants.REGEX_PURE_NUMBER);
    private static final Pattern PURE_ALPHA_PATTERN       = Pattern.compile(AppConstants.REGEX_PURE_ALPHA);
    private static final Pattern PURE_SPECIAL_PATTERN     = Pattern.compile(AppConstants.REGEX_PURE_SPECIAL);
    private static final Pattern ALPHANUMERIC_MIX_PATTERN = Pattern.compile(AppConstants.REGEX_ALPHANUMERIC_MIXED);

    private InputClassifier() {
        // Utility class — no instantiation
    }

    /**
     * Returns {@code true} if the token represents a valid number.
     * Supports integers, negative integers, and decimal values (e.g., "-100.75").
     *
     * @param token the input token; null or blank returns false
     */
    public static boolean isPureNumber(String token) {
        if (token == null || token.isBlank()) return false;
        return PURE_NUMBER_PATTERN.matcher(token).matches();
    }

    /**
     * Returns {@code true} if the token contains only ASCII alphabetic characters.
     * Examples: "A", "Test", "xyz"
     *
     * @param token the input token; null or blank returns false
     */
    public static boolean isPureAlpha(String token) {
        if (token == null || token.isBlank()) return false;
        return PURE_ALPHA_PATTERN.matcher(token).matches();
    }

    /**
     * Returns {@code true} if the token contains only non-alphanumeric,
     * non-whitespace characters. Examples: "$", "#", "@", "&amp;", "%"
     *
     * @param token the input token; null or blank returns false
     */
    public static boolean isPureSpecial(String token) {
        if (token == null || token.isBlank()) return false;
        return PURE_SPECIAL_PATTERN.matcher(token).matches();
    }

    /**
     * Returns {@code true} if the token contains a mix of letters AND digits
     * with no special characters or whitespace.
     * Examples: "A1B2", "Test123", "123ABC", "A9"
     *
     * @param token the input token; null or blank returns false
     */
    public static boolean isAlphanumericMixed(String token) {
        if (token == null || token.isBlank()) return false;
        return ALPHANUMERIC_MIX_PATTERN.matcher(token).matches();
    }

    /**
     * Returns {@code true} if the token is null, empty, or whitespace-only.
     * These tokens are always filtered before processing.
     *
     * @param token the input token
     */
    public static boolean isInvalid(String token) {
        return token == null || token.isBlank();
    }

    /**
     * Extracts and concatenates all digit characters from a token.
     * "A1B2" → "12", "Test123" → "123"
     *
     * @param token the alphanumeric token; null returns empty string
     * @return digit-only string, or empty string if none
     */
    public static String extractDigits(String token) {
        if (token == null) return "";
        return token.replaceAll("[^0-9]", "");
    }

    /**
     * Extracts all alphabetic characters from a token.
     * "A1B2" → "AB", "Test123" → "Test"
     *
     * @param token the alphanumeric token; null returns empty string
     * @return alpha-only string, or empty string if none
     */
    public static String extractAlphas(String token) {
        if (token == null) return "";
        return token.replaceAll("[^a-zA-Z]", "");
    }

    /**
     * Formats a {@link BigDecimal} for display.
     * Strips trailing zeros; uses integer format when the value is whole.
     * Examples: 22.0 → "22", -100.75 → "-100.75", 25.50 → "25.5"
     *
     * @param value the value to format; null returns null
     * @return formatted string representation
     */
    public static String formatNumber(BigDecimal value) {
        if (value == null) return null;
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() <= 0) {
            return stripped.toBigIntegerExact().toString();
        }
        return stripped.toPlainString();
    }
}
