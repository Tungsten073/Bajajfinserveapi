package com.dypatil.bfhl.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("NumberUtils Unit Tests")
class NumberUtilsTest {

    @Test
    @DisplayName("isOdd returns true for positive odd integers")
    void isOddPositive() {
        assertThat(NumberUtils.isOdd(new BigDecimal("7"))).isTrue();
        assertThat(NumberUtils.isOdd(new BigDecimal("1"))).isTrue();
        assertThat(NumberUtils.isOdd(new BigDecimal("999"))).isTrue();
    }

    @Test
    @DisplayName("isOdd returns true for negative odd integers")
    void isOddNegative() {
        assertThat(NumberUtils.isOdd(new BigDecimal("-7"))).isTrue();
    }

    @Test
    @DisplayName("isOdd returns false for even integers")
    void isOddEven() {
        assertThat(NumberUtils.isOdd(new BigDecimal("22"))).isFalse();
    }

    @Test
    @DisplayName("isOdd returns false for decimal values")
    void isOddDecimal() {
        assertThat(NumberUtils.isOdd(new BigDecimal("25.5"))).isFalse();
    }

    @Test
    @DisplayName("isOdd returns false for null")
    void isOddNull() {
        assertThat(NumberUtils.isOdd(null)).isFalse();
    }

    @Test
    @DisplayName("isEven returns true for positive even integers")
    void isEvenPositive() {
        assertThat(NumberUtils.isEven(new BigDecimal("22"))).isTrue();
        assertThat(NumberUtils.isEven(new BigDecimal("100"))).isTrue();
    }

    @Test
    @DisplayName("isEven returns true for zero")
    void isEvenZero() {
        assertThat(NumberUtils.isEven(new BigDecimal("0"))).isTrue();
    }

    @Test
    @DisplayName("isEven returns true for negative even integers")
    void isEvenNegative() {
        assertThat(NumberUtils.isEven(new BigDecimal("-10"))).isTrue();
    }

    @Test
    @DisplayName("isEven returns false for decimal values")
    void isEvenDecimal() {
        assertThat(NumberUtils.isEven(new BigDecimal("25.5"))).isFalse();
    }

    @Test
    @DisplayName("isWholeNumber returns true for integers")
    void isWholeNumberTrue() {
        assertThat(NumberUtils.isWholeNumber(new BigDecimal("5"))).isTrue();
        assertThat(NumberUtils.isWholeNumber(new BigDecimal("5.0"))).isTrue();
    }

    @Test
    @DisplayName("isWholeNumber returns false for decimals")
    void isWholeNumberFalse() {
        assertThat(NumberUtils.isWholeNumber(new BigDecimal("5.5"))).isFalse();
    }

    @Test
    @DisplayName("isWholeNumber returns false for null")
    void isWholeNumberNull() {
        assertThat(NumberUtils.isWholeNumber(null)).isFalse();
    }

    @Test
    @DisplayName("safeParse correctly parses integer strings")
    void safeParseInteger() {
        assertThat(NumberUtils.safeParse("42")).isEqualByComparingTo(new BigDecimal("42"));
    }

    @Test
    @DisplayName("safeParse correctly parses negative decimal strings")
    void safeParseNegativeDecimal() {
        assertThat(NumberUtils.safeParse("-100.75")).isEqualByComparingTo(new BigDecimal("-100.75"));
    }

    @Test
    @DisplayName("safeParse returns null for alphabetic input")
    void safeParseAlphaReturnsNull() {
        assertThat(NumberUtils.safeParse("ABC")).isNull();
    }

    @Test
    @DisplayName("safeParse returns null for null input")
    void safeParseNullReturnsNull() {
        assertThat(NumberUtils.safeParse(null)).isNull();
    }

    @Test
    @DisplayName("safeParse returns null for blank input")
    void safeParseBlankReturnsNull() {
        assertThat(NumberUtils.safeParse("   ")).isNull();
    }
}
