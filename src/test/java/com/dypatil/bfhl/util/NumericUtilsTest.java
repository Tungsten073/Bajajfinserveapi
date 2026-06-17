package com.dypatil.bfhl.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link NumericUtils} covering integers, decimals, and negatives.
 */
@DisplayName("NumericUtils Unit Tests")
class NumericUtilsTest {

    @Nested
    @DisplayName("isOdd()")
    class IsOdd {

        @Test void positiveOdd()       { assertThat(NumericUtils.isOdd(new BigDecimal("7"))).isTrue(); }
        @Test void largeOdd()          { assertThat(NumericUtils.isOdd(new BigDecimal("999"))).isTrue(); }
        @Test void negativeOdd()       { assertThat(NumericUtils.isOdd(new BigDecimal("-7"))).isTrue(); }
        @Test void evenReturnsFalse()  { assertThat(NumericUtils.isOdd(new BigDecimal("22"))).isFalse(); }
        @Test void decimalReturnsFalse(){ assertThat(NumericUtils.isOdd(new BigDecimal("25.5"))).isFalse(); }
        @Test void nullReturnsFalse()  { assertThat(NumericUtils.isOdd(null)).isFalse(); }
    }

    @Nested
    @DisplayName("isEven()")
    class IsEven {

        @Test void positiveEven()      { assertThat(NumericUtils.isEven(new BigDecimal("22"))).isTrue(); }
        @Test void largeEven()         { assertThat(NumericUtils.isEven(new BigDecimal("100"))).isTrue(); }
        @Test void zeroIsEven()        { assertThat(NumericUtils.isEven(new BigDecimal("0"))).isTrue(); }
        @Test void negativeEven()      { assertThat(NumericUtils.isEven(new BigDecimal("-10"))).isTrue(); }
        @Test void decimalReturnsFalse(){ assertThat(NumericUtils.isEven(new BigDecimal("25.5"))).isFalse(); }
        @Test void nullReturnsFalse()  { assertThat(NumericUtils.isEven(null)).isFalse(); }
    }

    @Nested
    @DisplayName("isWholeNumber()")
    class IsWholeNumber {

        @Test void integerIsWhole()    { assertThat(NumericUtils.isWholeNumber(new BigDecimal("5"))).isTrue(); }
        @Test void dotZeroIsWhole()    { assertThat(NumericUtils.isWholeNumber(new BigDecimal("5.0"))).isTrue(); }
        @Test void decimalIsNotWhole() { assertThat(NumericUtils.isWholeNumber(new BigDecimal("5.5"))).isFalse(); }
        @Test void nullReturnsFalse()  { assertThat(NumericUtils.isWholeNumber(null)).isFalse(); }
    }

    @Nested
    @DisplayName("isNegative()")
    class IsNegative {

        @Test void negativeIsTrue()    { assertThat(NumericUtils.isNegative(new BigDecimal("-1"))).isTrue(); }
        @Test void zeroIsFalse()       { assertThat(NumericUtils.isNegative(BigDecimal.ZERO)).isFalse(); }
        @Test void positiveIsFalse()   { assertThat(NumericUtils.isNegative(new BigDecimal("5"))).isFalse(); }
        @Test void nullReturnsFalse()  { assertThat(NumericUtils.isNegative(null)).isFalse(); }
    }

    @Nested
    @DisplayName("isDecimal()")
    class IsDecimal {

        @Test void decimalIsTrue()     { assertThat(NumericUtils.isDecimal(new BigDecimal("3.14"))).isTrue(); }
        @Test void integerIsFalse()    { assertThat(NumericUtils.isDecimal(new BigDecimal("5"))).isFalse(); }
        @Test void nullReturnsFalse()  { assertThat(NumericUtils.isDecimal(null)).isFalse(); }
    }

    @Nested
    @DisplayName("safeParse()")
    class SafeParse {

        @Test void parsesInteger()         { assertThat(NumericUtils.safeParse("42")).isEqualByComparingTo("42"); }
        @Test void parsesNegative()        { assertThat(NumericUtils.safeParse("-10")).isEqualByComparingTo("-10"); }
        @Test void parsesDecimal()         { assertThat(NumericUtils.safeParse("-100.75")).isEqualByComparingTo("-100.75"); }
        @Test void alphaReturnsNull()      { assertThat(NumericUtils.safeParse("ABC")).isNull(); }
        @Test void nullReturnsNull()       { assertThat(NumericUtils.safeParse(null)).isNull(); }
        @Test void blankReturnsNull()      { assertThat(NumericUtils.safeParse("   ")).isNull(); }
    }
}
