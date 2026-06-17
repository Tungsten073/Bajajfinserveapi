package com.dypatil.bfhl.validation;

import com.dypatil.bfhl.enums.TokenType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link InputValidator}.
 */
@DisplayName("InputValidator Unit Tests")
class InputValidatorTest {

    @Nested
    @DisplayName("filterInvalid()")
    class FilterInvalid {

        @Test void removesNulls() {
            List<String> result = InputValidator.filterInvalid(Arrays.asList("A", null, "1"));
            assertThat(result).containsExactly("A", "1");
        }

        @Test void removesEmptyStrings() {
            List<String> result = InputValidator.filterInvalid(Arrays.asList("A", "", "1"));
            assertThat(result).containsExactly("A", "1");
        }

        @Test void removesWhitespaceOnly() {
            List<String> result = InputValidator.filterInvalid(Arrays.asList("A", "   ", "\t", "1"));
            assertThat(result).containsExactly("A", "1");
        }

        @Test void nullInputReturnsEmpty() {
            assertThat(InputValidator.filterInvalid(null)).isEmpty();
        }

        @Test void preservesOrder() {
            List<String> result = InputValidator.filterInvalid(Arrays.asList("C", "A", "B"));
            assertThat(result).containsExactly("C", "A", "B");
        }
    }

    @Nested
    @DisplayName("hasDuplicates()")
    class HasDuplicates {

        @Test void detectsDuplicate() {
            assertThat(InputValidator.hasDuplicates(Arrays.asList("A", "B", "A"))).isTrue();
        }

        @Test void noDuplicatesReturnsFalse() {
            assertThat(InputValidator.hasDuplicates(Arrays.asList("A", "B", "C"))).isFalse();
        }

        @Test void emptyListReturnsFalse() {
            assertThat(InputValidator.hasDuplicates(Collections.emptyList())).isFalse();
        }

        @Test void singleElementReturnsFalse() {
            assertThat(InputValidator.hasDuplicates(List.of("A"))).isFalse();
        }
    }

    @Nested
    @DisplayName("deduplicate()")
    class Deduplicate {

        @Test void removesDuplicates() {
            List<String> result = InputValidator.deduplicate(Arrays.asList("A", "B", "A", "C"));
            assertThat(result).containsExactly("A", "B", "C");
        }

        @Test void preservesInsertionOrder() {
            List<String> result = InputValidator.deduplicate(Arrays.asList("C", "A", "B", "A"));
            assertThat(result).containsExactly("C", "A", "B");
        }

        @Test void noDuplicatesUnchanged() {
            List<String> result = InputValidator.deduplicate(Arrays.asList("X", "Y", "Z"));
            assertThat(result).containsExactly("X", "Y", "Z");
        }
    }

    @Nested
    @DisplayName("classify()")
    class Classify {

        @Test void classifiesNumber()           { assertThat(InputValidator.classify("22")).isEqualTo(TokenType.NUMBER); }
        @Test void classifiesNegativeNumber()   { assertThat(InputValidator.classify("-10")).isEqualTo(TokenType.NUMBER); }
        @Test void classifiesDecimalNumber()    { assertThat(InputValidator.classify("25.5")).isEqualTo(TokenType.NUMBER); }
        @Test void classifiesAlphabet()         { assertThat(InputValidator.classify("ABC")).isEqualTo(TokenType.ALPHABET); }
        @Test void classifiesSpecialChar()      { assertThat(InputValidator.classify("$")).isEqualTo(TokenType.SPECIAL_CHARACTER); }
        @Test void classifiesAlphanumeric()     { assertThat(InputValidator.classify("A1B2")).isEqualTo(TokenType.ALPHANUMERIC); }
        @Test void classifiesNullAsInvalid()    { assertThat(InputValidator.classify(null)).isEqualTo(TokenType.INVALID); }
        @Test void classifiesBlankAsInvalid()   { assertThat(InputValidator.classify("   ")).isEqualTo(TokenType.INVALID); }
    }
}
