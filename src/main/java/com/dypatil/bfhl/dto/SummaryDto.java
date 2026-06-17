package com.dypatil.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary statistics for a single BFHL processing request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Summary of element processing counts")
public class SummaryDto {

    @JsonProperty("total_elements_received")
    @Schema(description = "Total number of elements in the original input array (including nulls and invalid entries)", example = "8")
    private int totalElementsReceived;

    @JsonProperty("valid_elements_processed")
    @Schema(description = "Number of elements that passed validation and were processed", example = "6")
    private int validElementsProcessed;

    @JsonProperty("invalid_elements_ignored")
    @Schema(description = "Number of elements ignored (null, empty, or whitespace-only)", example = "2")
    private int invalidElementsIgnored;
}
