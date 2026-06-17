package com.dypatil.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Full response DTO for POST /bfhl.
 * Contains all categorized data, statistics, and metadata fields
 * as specified in the D.Y.Patil Campus Hiring assignment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Categorized and analyzed response for the BFHL input array")
public class BfhlResponse {

    @JsonProperty("is_success")
    @Schema(description = "Indicates whether the request was processed successfully", example = "true")
    private boolean success;

    @JsonProperty("request_id")
    @Schema(description = "Echo of the X-Request-Id header value", example = "REQ-1001")
    private String requestId;

    @JsonProperty("odd_numbers")
    @Schema(description = "List of odd integer values found in the input", example = "[\"1\", \"7\"]")
    private List<String> oddNumbers;

    @JsonProperty("even_numbers")
    @Schema(description = "List of even integer values found in the input", example = "[\"22\"]")
    private List<String> evenNumbers;

    @JsonProperty("alphabets")
    @Schema(description = "List of alphabetic strings found in the input (including those extracted from alphanumeric inputs)",
            example = "[\"A\", \"B\"]")
    private List<String> alphabets;

    @JsonProperty("special_characters")
    @Schema(description = "List of special character strings found in the input", example = "[\"$\"]")
    private List<String> specialCharacters;

    @JsonProperty("sum")
    @Schema(description = "Sum of all numeric values as a string. Uses integer format when result is whole number.", example = "30")
    private String sum;

    @JsonProperty("largest_number")
    @Schema(description = "Largest numeric value in the input as a string", example = "22")
    private String largestNumber;

    @JsonProperty("smallest_number")
    @Schema(description = "Smallest numeric value in the input as a string", example = "1")
    private String smallestNumber;

    @JsonProperty("alphabet_count")
    @Schema(description = "Total count of individual alphabet characters across all alphabetic inputs", example = "2")
    private int alphabetCount;

    @JsonProperty("number_count")
    @Schema(description = "Total count of distinct numeric values processed", example = "3")
    private int numberCount;

    @JsonProperty("special_character_count")
    @Schema(description = "Total count of special character entries processed", example = "1")
    private int specialCharacterCount;

    @JsonProperty("contains_duplicates")
    @Schema(description = "True if the original input (before deduplication) contained duplicate values", example = "false")
    private boolean containsDuplicates;

    @JsonProperty("alphabet_frequency")
    @Schema(description = "Frequency map of each uppercase alphabet character across all alphabetic inputs",
            example = "{\"A\": 3, \"B\": 2}")
    private Map<String, Integer> alphabetFrequency;

    @JsonProperty("unique_element_count")
    @Schema(description = "Count of unique valid elements after deduplication", example = "6")
    private Integer uniqueElementCount;

    @JsonProperty("sorted_numbers")
    @Schema(description = "All numeric values sorted in ascending order", example = "[\"-100.75\", \"-10\", \"5\", \"25.5\"]")
    private List<String> sortedNumbers;

    @JsonProperty("vowel_count")
    @Schema(description = "Total count of vowels across all alphabetical inputs", example = "3")
    private Integer vowelCount;

    @JsonProperty("consonant_count")
    @Schema(description = "Total count of consonants across all alphabetical inputs", example = "8")
    private Integer consonantCount;

    @JsonProperty("longest_alphabetic_value")
    @Schema(description = "The longest alphabetical string received in the input", example = "\"Test\"")
    private String longestAlphabeticValue;

    @JsonProperty("shortest_alphabetic_value")
    @Schema(description = "The shortest alphabetical string received in the input", example = "\"A\"")
    private String shortestAlphabeticValue;

    @JsonProperty("processing_time_ms")
    @Schema(description = "Time taken to process the request in milliseconds", example = "15")
    private long processingTimeMs;

    @JsonProperty("summary")
    @Schema(description = "Summary of how many elements were received, processed, and ignored")
    private SummaryDto summary;

    @JsonProperty("correlation_id")
    @Schema(description = "Correlation ID returned for large payloads (>10,000 elements) during async processing",
            example = "ASYNC-7f3a2b1c-4d5e-6f7a-8b9c-0d1e2f3a4b5c")
    private String correlationId;
}
