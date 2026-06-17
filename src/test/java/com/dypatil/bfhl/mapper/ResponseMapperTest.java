package com.dypatil.bfhl.mapper;

import com.dypatil.bfhl.dto.BfhlResponse;
import com.dypatil.bfhl.model.ProcessingResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ResponseMapper}.
 */
@DisplayName("ResponseMapper Unit Tests")
class ResponseMapperTest {

    private ProcessingResult buildResult(BigDecimal sum, BigDecimal largest, BigDecimal smallest) {
        return ProcessingResult.builder()
                .oddNumbers(List.of("1", "7"))
                .evenNumbers(List.of("22"))
                .alphabets(List.of("A", "B"))
                .specialCharacters(List.of("$"))
                .sum(sum)
                .largestNumber(largest)
                .smallestNumber(smallest)
                .alphabetCount(2)
                .numberCount(3)
                .specialCharacterCount(1)
                .containsDuplicates(false)
                .alphabetFrequency(new TreeMap<>(Map.of("A", 1, "B", 1)))
                .uniqueElementCount(6)
                .sortedNumbers(List.of("1", "7", "22"))
                .vowelCount(1)
                .consonantCount(1)
                .longestAlphabeticValue("B")
                .shortestAlphabeticValue("A")
                .totalElementsReceived(6)
                .validElementsProcessed(6)
                .invalidElementsIgnored(0)
                .build();
    }

    @Test
    @DisplayName("Maps all required fields correctly")
    void mapsAllFields() {
        ProcessingResult r = buildResult(new BigDecimal("30"), new BigDecimal("22"), new BigDecimal("1"));
        BfhlResponse res   = ResponseMapper.toResponse(r, "REQ-1001", 12L, null);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getRequestId()).isEqualTo("REQ-1001");
        assertThat(res.getSum()).isEqualTo("30");
        assertThat(res.getLargestNumber()).isEqualTo("22");
        assertThat(res.getSmallestNumber()).isEqualTo("1");
        assertThat(res.getOddNumbers()).containsExactly("1", "7");
        assertThat(res.getEvenNumbers()).containsExactly("22");
        assertThat(res.getAlphabets()).containsExactly("A", "B");
        assertThat(res.getSpecialCharacters()).containsExactly("$");
        assertThat(res.getAlphabetCount()).isEqualTo(2);
        assertThat(res.getNumberCount()).isEqualTo(3);
        assertThat(res.getSpecialCharacterCount()).isEqualTo(1);
        assertThat(res.isContainsDuplicates()).isFalse();
        assertThat(res.getVowelCount()).isEqualTo(1);
        assertThat(res.getConsonantCount()).isEqualTo(1);
        assertThat(res.getLongestAlphabeticValue()).isEqualTo("B");
        assertThat(res.getShortestAlphabeticValue()).isEqualTo("A");
        assertThat(res.getProcessingTimeMs()).isEqualTo(12L);
        assertThat(res.getCorrelationId()).isNull();
        assertThat(res.getSummary()).isNotNull();
        assertThat(res.getSummary().getTotalElementsReceived()).isEqualTo(6);
    }

    @Test
    @DisplayName("Sets correlation_id when provided")
    void setsCorrelationId() {
        ProcessingResult r = buildResult(BigDecimal.ZERO, null, null);
        BfhlResponse res   = ResponseMapper.toResponse(r, null, 5L, "ASYNC-abc");
        assertThat(res.getCorrelationId()).isEqualTo("ASYNC-abc");
    }

    @Test
    @DisplayName("Returns 0 for null sum")
    void nullSumBecomesZero() {
        ProcessingResult r = buildResult(null, null, null);
        BfhlResponse res   = ResponseMapper.toResponse(r, null, 1L, null);
        assertThat(res.getSum()).isEqualTo("0");
    }

    @Test
    @DisplayName("Returns null for null largest/smallest")
    void nullLargestSmallestRemainsNull() {
        ProcessingResult r = buildResult(BigDecimal.ZERO, null, null);
        BfhlResponse res   = ResponseMapper.toResponse(r, null, 1L, null);
        assertThat(res.getLargestNumber()).isNull();
        assertThat(res.getSmallestNumber()).isNull();
    }

    @Test
    @DisplayName("Formats decimal sum correctly")
    void decimalSumFormatted() {
        ProcessingResult r = buildResult(new BigDecimal("-80.25"), new BigDecimal("25.5"), new BigDecimal("-100.75"));
        BfhlResponse res   = ResponseMapper.toResponse(r, null, 1L, null);
        assertThat(res.getSum()).isEqualTo("-80.25");
        assertThat(res.getLargestNumber()).isEqualTo("25.5");
        assertThat(res.getSmallestNumber()).isEqualTo("-100.75");
    }
}
