package com.dypatil.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for POST /bfhl.
 * Accepts a mixed array of strings representing numbers, alphabets,
 * special characters, and alphanumeric strings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload containing a mixed array of input values")
public class BfhlRequest {

    @NotNull(message = "data field must not be null")
    @JsonProperty("data")
    @Schema(
            description = "Mixed array of input values. Supports numbers (including negatives and decimals), " +
                    "alphabets, special characters, and alphanumeric strings. " +
                    "Null values and empty/whitespace strings are ignored.",
            example = "[\"A\", \"1\", \"22\", \"$\", \"B\", \"7\"]"
    )
    private List<String> data;
}
