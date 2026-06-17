package com.dypatil.bfhl.mapper;

import com.dypatil.bfhl.dto.BfhlResponse;
import com.dypatil.bfhl.dto.SummaryDto;
import com.dypatil.bfhl.model.ProcessingResult;
import com.dypatil.bfhl.util.InputClassifier;

/**
 * Stateless mapper that converts a {@link ProcessingResult} domain model into a
 * {@link BfhlResponse} DTO. Keeps all DTO construction logic in one place,
 * so the service layer never manually builds response objects.
 */
public final class ResponseMapper {

    private ResponseMapper() {
        // Utility class — no instantiation
    }

    /**
     * Maps a fully-populated {@link ProcessingResult} to a {@link BfhlResponse}.
     *
     * @param result        the completed processing result
     * @param requestId     the echoed X-Request-Id header value (may be null)
     * @param durationMs    total processing time in milliseconds
     * @param correlationId async correlation ID for large payloads (null for normal requests)
     * @return a fully-populated BfhlResponse ready for serialisation
     */
    public static BfhlResponse toResponse(
            ProcessingResult result,
            String requestId,
            long durationMs,
            String correlationId) {

        return BfhlResponse.builder()
                .success(true)
                .requestId(requestId)
                .oddNumbers(result.getOddNumbers())
                .evenNumbers(result.getEvenNumbers())
                .alphabets(result.getAlphabets())
                .specialCharacters(result.getSpecialCharacters())
                .sum(formatSum(result))
                .largestNumber(formatOptional(result.getLargestNumber()))
                .smallestNumber(formatOptional(result.getSmallestNumber()))
                .alphabetCount(result.getAlphabetCount())
                .numberCount(result.getNumberCount())
                .specialCharacterCount(result.getSpecialCharacterCount())
                .containsDuplicates(result.isContainsDuplicates())
                .alphabetFrequency(isNullOrEmpty(result.getAlphabetFrequency()) ? null : result.getAlphabetFrequency())
                .uniqueElementCount(result.getUniqueElementCount())
                .sortedNumbers(isNullOrEmpty(result.getSortedNumbers()) ? null : result.getSortedNumbers())
                .vowelCount(result.getVowelCount())
                .consonantCount(result.getConsonantCount())
                .longestAlphabeticValue(result.getLongestAlphabeticValue())
                .shortestAlphabeticValue(result.getShortestAlphabeticValue())
                .processingTimeMs(durationMs)
                .summary(toSummary(result))
                .correlationId(correlationId)
                .build();
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static String formatSum(ProcessingResult result) {
        if (result.getSum() == null) return "0";
        return InputClassifier.formatNumber(result.getSum());
    }

    private static String formatOptional(java.math.BigDecimal value) {
        if (value == null) return null;
        return InputClassifier.formatNumber(value);
    }

    private static SummaryDto toSummary(ProcessingResult result) {
        return SummaryDto.builder()
                .totalElementsReceived(result.getTotalElementsReceived())
                .validElementsProcessed(result.getValidElementsProcessed())
                .invalidElementsIgnored(result.getInvalidElementsIgnored())
                .build();
    }

    private static <K, V> boolean isNullOrEmpty(java.util.Map<K, V> map) {
        return map == null || map.isEmpty();
    }

    private static boolean isNullOrEmpty(java.util.List<?> list) {
        return list == null || list.isEmpty();
    }
}
