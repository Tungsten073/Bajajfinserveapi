package com.dypatil.bfhl.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("InputClassifier Unit Tests")
class InputClassifierTest {

    @Nested
    @DisplayName("isPureNumber()")
    class IsPureNumber {

        @ParameterizedTest(name = "\"{0}\" should be detected as a pure number")
        @ValueSource(strings = {"1", "22", "100", "-10", "25.5", "-100.75", "0", "999"})
        void recognisesValidNumbers(String token) {
            assertThat(InputClassifier.isPureNumber(token)).isTrue();
        }

        @ParameterizedTest(name = "\"{0}\" should NOT be detected as a pure number")
        @ValueSource(strings = {"A", "ABC", "A1B2", "$", "#", "", "  "})
        void rejectsNonNumbers(String token) {
            assertThat(InputClassifier.isPureNumber(token)).isFalse();
        }

        @Test
        @DisplayName("null returns false")
        void nullReturnsFalse() {
            assertThat(InputClassifier.isPureNumber(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("isPureAlpha()")
    class IsPureAlpha {

        @ParameterizedTest(name = "\"{0}\" should be detected as pure alpha")
        @ValueSource(strings = {"A", "B", "ABC", "xyz", "Test", "Hello"})
        void recognisesAlpha(String token) {
            assertThat(InputClassifier.isPureAlpha(token)).isTrue();
        }

        @ParameterizedTest(name = "\"{0}\" should NOT be detected as pure alpha")
        @ValueSource(strings = {"1", "A1", "A1B2", "$", "Test123", ""})
        void rejectsNonAlpha(String token) {
            assertThat(InputClassifier.isPureAlpha(token)).isFalse();
        }
    }

    @Nested
    @DisplayName("isPureSpecial()")
    class IsPureSpecial {

        @ParameterizedTest(name = "\"{0}\" should be detected as pure special")
        @ValueSource(strings = {"$", "#", "@", "&", "%", "!"})
        void recognisesSpecial(String token) {
            assertThat(InputClassifier.isPureSpecial(token)).isTrue();
        }

        @ParameterizedTest(name = "\"{0}\" should NOT be detected as pure special")
        @ValueSource(strings = {"A", "1", "A1", "A$", ""})
        void rejectsNonSpecial(String token) {
            assertThat(InputClassifier.isPureSpecial(token)).isFalse();
        }
    }

    @Nested
    @DisplayName("isAlphanumericMixed()")
    class IsAlphanumericMixed {

        @ParameterizedTest(name = "\"{0}\" should be detected as alphanumeric mixed")
        @ValueSource(strings = {"A1B2", "Test123", "123ABC", "A9"})
        void recognisesMixed(String token) {
            assertThat(InputClassifier.isAlphanumericMixed(token)).isTrue();
        }

        @ParameterizedTest(name = "\"{0}\" should NOT be detected as alphanumeric mixed")
        @ValueSource(strings = {"A", "123", "$", "A$1", "", "  "})
        void rejectsNonMixed(String token) {
            assertThat(InputClassifier.isAlphanumericMixed(token)).isFalse();
        }
    }

    @Nested
    @DisplayName("isInvalid()")
    class IsInvalid {

        @Test
        void nullIsInvalid() {
            assertThat(InputClassifier.isInvalid(null)).isTrue();
        }

        @Test
        void emptyStringIsInvalid() {
            assertThat(InputClassifier.isInvalid("")).isTrue();
        }

        @Test
        void whitespaceOnlyIsInvalid() {
            assertThat(InputClassifier.isInvalid("   ")).isTrue();
        }

        @Test
        void validTokenIsNotInvalid() {
            assertThat(InputClassifier.isInvalid("A")).isFalse();
        }
    }

    @Nested
    @DisplayName("extractDigits()")
    class ExtractDigits {

        @Test
        void extractsDigitsFromMixed() {
            assertThat(InputClassifier.extractDigits("A1B2")).isEqualTo("12");
        }

        @Test
        void extractsDigitsFromTest123() {
            assertThat(InputClassifier.extractDigits("Test123")).isEqualTo("123");
        }

        @Test
        void returnsEmptyForPureAlpha() {
            assertThat(InputClassifier.extractDigits("ABC")).isEmpty();
        }

        @Test
        void returnsEmptyForNull() {
            assertThat(InputClassifier.extractDigits(null)).isEmpty();
        }
    }

    @Nested
    @DisplayName("extractAlphas()")
    class ExtractAlphas {

        @Test
        void extractsAlphasFromMixed() {
            assertThat(InputClassifier.extractAlphas("A1B2")).isEqualTo("AB");
        }

        @Test
        void extractsAlphasFromTest123() {
            assertThat(InputClassifier.extractAlphas("Test123")).isEqualTo("Test");
        }

        @Test
        void returnsEmptyForPureNumber() {
            assertThat(InputClassifier.extractAlphas("123")).isEmpty();
        }

        @Test
        void returnsEmptyForNull() {
            assertThat(InputClassifier.extractAlphas(null)).isEmpty();
        }
    }

    @Nested
    @DisplayName("formatNumber()")
    class FormatNumber {

        @Test
        void formatsIntegerWithoutDecimal() {
            assertThat(InputClassifier.formatNumber(new BigDecimal("22.0"))).isEqualTo("22");
        }

        @Test
        void formatsNegativeInteger() {
            assertThat(InputClassifier.formatNumber(new BigDecimal("-10.0"))).isEqualTo("-10");
        }

        @Test
        void formatsDecimal() {
            assertThat(InputClassifier.formatNumber(new BigDecimal("25.5"))).isEqualTo("25.5");
        }

        @Test
        void formatsNegativeDecimal() {
            assertThat(InputClassifier.formatNumber(new BigDecimal("-100.75"))).isEqualTo("-100.75");
        }

        @Test
        void returnsNullForNull() {
            assertThat(InputClassifier.formatNumber(null)).isNull();
        }
    }
}
