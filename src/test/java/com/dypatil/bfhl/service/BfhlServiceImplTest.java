package com.dypatil.bfhl.service;

import com.dypatil.bfhl.dto.BfhlRequest;
import com.dypatil.bfhl.dto.BfhlResponse;
import com.dypatil.bfhl.service.impl.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Service-layer unit tests — no Spring context, direct instantiation only.
 * Covers all functional scenarios from the PDF including edge cases.
 */
@DisplayName("BfhlServiceImpl — Service Unit Tests")
class BfhlServiceImplTest {

    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BfhlServiceImpl();
    }

    // =========================================================================
    // PDF Example 1: ["A","1","22","$","B","7"]
    // =========================================================================
    @Nested
    @DisplayName("Example 1 — Basic mixed input")
    class Example1 {
        private BfhlResponse r;

        @BeforeEach
        void go() {
            r = service.process(req(List.of("A", "1", "22", "$", "B", "7")), "REQ-1001");
        }

        @Test void isSuccess()              { assertThat(r.isSuccess()).isTrue(); }
        @Test void requestId()              { assertThat(r.getRequestId()).isEqualTo("REQ-1001"); }
        @Test void oddNumbers()             { assertThat(r.getOddNumbers()).containsExactlyInAnyOrder("1", "7"); }
        @Test void evenNumbers()            { assertThat(r.getEvenNumbers()).containsExactlyInAnyOrder("22"); }
        @Test void alphabets()              { assertThat(r.getAlphabets()).containsExactlyInAnyOrder("A", "B"); }
        @Test void specialCharacters()      { assertThat(r.getSpecialCharacters()).containsExactlyInAnyOrder("$"); }
        @Test void sum()                    { assertThat(r.getSum()).isEqualTo("30"); }
        @Test void largestNumber()          { assertThat(r.getLargestNumber()).isEqualTo("22"); }
        @Test void smallestNumber()         { assertThat(r.getSmallestNumber()).isEqualTo("1"); }
        @Test void alphabetCount()          { assertThat(r.getAlphabetCount()).isEqualTo(2); }
        @Test void numberCount()            { assertThat(r.getNumberCount()).isEqualTo(3); }
        @Test void specialCharacterCount()  { assertThat(r.getSpecialCharacterCount()).isEqualTo(1); }
        @Test void noDuplicates()           { assertThat(r.isContainsDuplicates()).isFalse(); }
        @Test void sortedNumbers()          { assertThat(r.getSortedNumbers()).containsExactly("1", "7", "22"); }
        @Test void summaryReceived()        { assertThat(r.getSummary().getTotalElementsReceived()).isEqualTo(6); }
        @Test void summaryProcessed()       { assertThat(r.getSummary().getValidElementsProcessed()).isEqualTo(6); }
        @Test void summaryIgnored()         { assertThat(r.getSummary().getInvalidElementsIgnored()).isZero(); }
    }

    // =========================================================================
    // PDF Example 2: ["A1B2","100","#","Test123","Z","55"]
    // =========================================================================
    @Nested
    @DisplayName("Example 2 — Alphanumeric extraction")
    class Example2 {
        private BfhlResponse r;

        @BeforeEach
        void go() {
            r = service.process(req(List.of("A1B2", "100", "#", "Test123", "Z", "55")), "REQ-1002");
        }

        @Test void oddNumbers()    { assertThat(r.getOddNumbers()).containsExactlyInAnyOrder("123", "55"); }
        @Test void evenNumbers()   { assertThat(r.getEvenNumbers()).containsExactlyInAnyOrder("12", "100"); }
        @Test void specialChars()  { assertThat(r.getSpecialCharacters()).containsExactlyInAnyOrder("#"); }
        @Test void alphabetCount() { assertThat(r.getAlphabetCount()).isEqualTo(7); }      // A,B,T,e,s,t,Z
        @Test void numberCount()   { assertThat(r.getNumberCount()).isEqualTo(4); }        // 12,100,123,55
        @Test void alphabetsPresent() {
            assertThat(r.getAlphabets()).contains("A", "B", "T", "E", "S", "Z");
        }
    }

    // =========================================================================
    // PDF Example 3: ["10","10","A","A","",null,"&","5"]
    // =========================================================================
    @Nested
    @DisplayName("Example 3 — Duplicates, nulls, and empty strings")
    class Example3 {
        private BfhlResponse r;

        @BeforeEach
        void go() {
            r = service.process(req(Arrays.asList("10", "10", "A", "A", "", null, "&", "5")), "REQ-1003");
        }

        @Test void containsDuplicates()     { assertThat(r.isContainsDuplicates()).isTrue(); }
        @Test void uniqueElementCount()     { assertThat(r.getUniqueElementCount()).isEqualTo(4); }
        @Test void oddNumbers()             { assertThat(r.getOddNumbers()).containsExactlyInAnyOrder("5"); }
        @Test void evenNumbers()            { assertThat(r.getEvenNumbers()).containsExactlyInAnyOrder("10"); }
        @Test void alphabets()              { assertThat(r.getAlphabets()).containsExactlyInAnyOrder("A"); }
        @Test void specialCharacters()      { assertThat(r.getSpecialCharacters()).containsExactlyInAnyOrder("&"); }
        @Test void sum()                    { assertThat(r.getSum()).isEqualTo("15"); }
        @Test void summaryIgnored()         { assertThat(r.getSummary().getInvalidElementsIgnored()).isEqualTo(2); }
        @Test void summaryTotal()           { assertThat(r.getSummary().getTotalElementsReceived()).isEqualTo(8); }
    }

    // =========================================================================
    // PDF Example 4: ["-10","25.5","-100.75","B","@","5","A9"]
    // =========================================================================
    @Nested
    @DisplayName("Example 4 — Negative numbers and decimals")
    class Example4 {
        private BfhlResponse r;

        @BeforeEach
        void go() {
            r = service.process(req(List.of("-10", "25.5", "-100.75", "B", "@", "5", "A9")), "REQ-1004");
        }

        @Test void oddNumbers()    { assertThat(r.getOddNumbers()).containsExactlyInAnyOrder("5", "9"); }
        @Test void evenNumbers()   { assertThat(r.getEvenNumbers()).containsExactlyInAnyOrder("-10"); }
        @Test void alphabets()     { assertThat(r.getAlphabets()).contains("B", "A"); }
        @Test void specialChars()  { assertThat(r.getSpecialCharacters()).containsExactlyInAnyOrder("@"); }
        @Test void largestNumber() { assertThat(r.getLargestNumber()).isEqualTo("25.5"); }
        @Test void smallestNumber(){ assertThat(r.getSmallestNumber()).isEqualTo("-100.75"); }
        @Test void noDuplicates()  { assertThat(r.isContainsDuplicates()).isFalse(); }
        @Test void sortedAsc() {
            List<String> sorted = r.getSortedNumbers();
            assertThat(sorted.get(0)).isEqualTo("-100.75");
            assertThat(sorted.get(sorted.size() - 1)).isEqualTo("25.5");
        }
    }

    // =========================================================================
    // Alphabet frequency
    // =========================================================================
    @Nested
    @DisplayName("Alphabet frequency")
    class AlphabetFrequency {

        @Test void countEachLetterCorrectly() {
            BfhlResponse r = service.process(req(List.of("A", "AB", "AAB")), null);
            assertThat(r.getAlphabetFrequency()).containsEntry("A", 4);
            assertThat(r.getAlphabetFrequency()).containsEntry("B", 2);
        }

        @Test void frequencyIsNullWhenNoAlphabets() {
            BfhlResponse r = service.process(req(List.of("1", "2")), null);
            assertThat(r.getAlphabetFrequency()).isNull();
        }
    }

    // =========================================================================
    // Vowel and consonant counts
    // =========================================================================
    @Nested
    @DisplayName("Vowel and consonant counting")
    class VowelConsonant {

        @Test void countsCorrectly() {
            BfhlResponse r = service.process(req(List.of("ABC", "AEIOU")), null);
            assertThat(r.getVowelCount()).isEqualTo(6);
            assertThat(r.getConsonantCount()).isEqualTo(2);
        }
    }

    // =========================================================================
    // Longest / shortest
    // =========================================================================
    @Nested
    @DisplayName("Longest and shortest alphabetic value")
    class LongestShortest {

        @Test void longestAndShortest() {
            BfhlResponse r = service.process(req(List.of("A", "BC", "XYZ")), null);
            assertThat(r.getLongestAlphabeticValue()).isEqualTo("XYZ");
            assertThat(r.getShortestAlphabeticValue()).isEqualTo("A");
        }

        @Test void nullWhenNoAlphabets() {
            BfhlResponse r = service.process(req(List.of("1", "$")), null);
            assertThat(r.getLongestAlphabeticValue()).isNull();
            assertThat(r.getShortestAlphabeticValue()).isNull();
        }
    }

    // =========================================================================
    // Edge cases
    // =========================================================================
    @Nested
    @DisplayName("Edge cases")
    class EdgeCases {

        @Test void emptyDataListSucceeds() {
            BfhlResponse r = service.process(req(Collections.emptyList()), null);
            assertThat(r.isSuccess()).isTrue();
            assertThat(r.getSum()).isEqualTo("0");
            assertThat(r.getNumberCount()).isZero();
        }

        @Test void allNullsAreIgnored() {
            BfhlResponse r = service.process(req(Arrays.asList(null, null)), null);
            assertThat(r.getSummary().getInvalidElementsIgnored()).isEqualTo(2);
            assertThat(r.getSummary().getValidElementsProcessed()).isZero();
        }

        @Test void whitespaceOnlyIgnored() {
            BfhlResponse r = service.process(req(Arrays.asList("   ", "\t", "5")), null);
            assertThat(r.getNumberCount()).isEqualTo(1);
            assertThat(r.getSummary().getInvalidElementsIgnored()).isEqualTo(2);
        }

        @Test void decimalsNotInOddOrEven() {
            BfhlResponse r = service.process(req(List.of("25.5", "-100.75")), null);
            assertThat(r.getOddNumbers()).isEmpty();
            assertThat(r.getEvenNumbers()).isEmpty();
            assertThat(r.getNumberCount()).isEqualTo(2);
        }

        @Test void zeroIsEven() {
            BfhlResponse r = service.process(req(List.of("0")), null);
            assertThat(r.getEvenNumbers()).containsExactly("0");
            assertThat(r.getOddNumbers()).isEmpty();
        }

        @Test void negativeEvenClassified() {
            BfhlResponse r = service.process(req(List.of("-10")), null);
            assertThat(r.getEvenNumbers()).containsExactly("-10");
        }

        @Test void negativeOddClassified() {
            BfhlResponse r = service.process(req(List.of("-7")), null);
            assertThat(r.getOddNumbers()).containsExactly("-7");
        }

        @Test void nullRequestIdReturnedAsNull() {
            BfhlResponse r = service.process(req(List.of("1")), null);
            assertThat(r.getRequestId()).isNull();
        }

        @Test void asyncReturnsCorrelationId() {
            BfhlResponse r = service.processAsync(req(List.of("1", "A")), "REQ-X");
            assertThat(r.getCorrelationId()).startsWith("ASYNC-");
        }

        @Test void asyncResultIsSuccess() {
            BfhlResponse r = service.processAsync(req(List.of("1")), null);
            assertThat(r.isSuccess()).isTrue();
        }
    }

    // =========================================================================
    // Summary object
    // =========================================================================
    @Nested
    @DisplayName("Summary object")
    class SummaryObject {

        @Test void correctCounts() {
            BfhlResponse r = service.process(req(Arrays.asList("1", "A", "", null, "  ", "$")), null);
            assertThat(r.getSummary().getTotalElementsReceived()).isEqualTo(6);
            assertThat(r.getSummary().getValidElementsProcessed()).isEqualTo(3);
            assertThat(r.getSummary().getInvalidElementsIgnored()).isEqualTo(3);
        }
    }

    // =========================================================================
    // Async large payload
    // =========================================================================
    @Nested
    @DisplayName("Large payload processing")
    class LargePayload {

        @Test void processes100kElements() {
            List<String> data = new java.util.ArrayList<>();
            for (int i = 0; i < 100_000; i++) data.add(String.valueOf(i));
            BfhlResponse r = service.process(req(data), "LARGE");
            assertThat(r.isSuccess()).isTrue();
            assertThat(r.getNumberCount()).isGreaterThan(0);
        }
    }

    // =========================================================================
    // Helper
    // =========================================================================

    private BfhlRequest req(List<String> data) {
        return BfhlRequest.builder().data(data).build();
    }
}
