package com.dypatil.bfhl.util;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Numeric utility methods covering integers, decimals, and negative numbers.
 * Provides parity checks, whole-number detection, and safe parsing.
 * All methods are stateless pure functions.
 */
public final class NumericUtils {

    private NumericUtils() {
        // Utility class — no instantiation
    }

    /**
     * Returns {@code true} if {@code value} is an odd integer.
     * Decimal values (e.g., 25.5) are classified as neither odd nor even.
     * Negative odd integers (e.g., -7) return {@code true}.
     *
     * @param value the value to test
     * @return true if value is an odd integer, false otherwise
     */
    public static boolean isOdd(BigDecimal value) {
        if (!isWholeNumber(value)) return false;
        BigInteger absInt = value.toBigIntegerExact().abs();
        return absInt.mod(BigInteger.TWO).compareTo(BigInteger.ONE) == 0;
    }

    /**
     * Returns {@code true} if {@code value} is an even integer (including 0 and negative evens).
     * Decimal values return {@code false}.
     *
     * @param value the value to test
     * @return true if value is an even integer, false otherwise
     */
    public static boolean isEven(BigDecimal value) {
        if (!isWholeNumber(value)) return false;
        BigInteger absInt = value.toBigIntegerExact().abs();
        return absInt.mod(BigInteger.TWO).compareTo(BigInteger.ZERO) == 0;
    }

    /**
     * Returns {@code true} if {@code value} has no fractional part.
     * Handles values like 5.0 (whole) and 5.5 (not whole).
     *
     * @param value the value to test; null returns false
     * @return true if the value is a whole number
     */
    public static boolean isWholeNumber(BigDecimal value) {
        if (value == null) return false;
        try {
            value.toBigIntegerExact();
            return true;
        } catch (ArithmeticException e) {
            return false;
        }
    }

    /**
     * Returns {@code true} if {@code value} is strictly negative (less than zero).
     *
     * @param value the value to test; null returns false
     * @return true if value &lt; 0
     */
    public static boolean isNegative(BigDecimal value) {
        if (value == null) return false;
        return value.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Returns {@code true} if {@code value} is a decimal (has a fractional part).
     *
     * @param value the value to test; null returns false
     * @return true if the value has a non-zero fractional part
     */
    public static boolean isDecimal(BigDecimal value) {
        return value != null && !isWholeNumber(value);
    }

    /**
     * Safely parses a string to {@link BigDecimal}.
     * Supports integers, negative integers, and decimal values.
     *
     * @param token the string to parse; null or blank returns null
     * @return parsed BigDecimal, or null if parsing fails
     */
    public static BigDecimal safeParse(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            return new BigDecimal(token.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
