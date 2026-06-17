package com.dypatil.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardised error response DTO returned by the global exception handler.
 * Stack traces are never included.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response envelope")
public class ErrorResponse {

    @JsonProperty("is_success")
    @Schema(description = "Always false for error responses", example = "false")
    private boolean success;

    @JsonProperty("status")
    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @JsonProperty("error")
    @Schema(description = "Short error type description", example = "Bad Request")
    private String error;

    @JsonProperty("message")
    @Schema(description = "Human-readable error message", example = "data field must not be null")
    private String message;

    @JsonProperty("validation_errors")
    @Schema(description = "List of field-level validation errors (present only on 400 validation failures)")
    private List<String> validationErrors;

    @JsonProperty("timestamp")
    @Schema(description = "ISO-8601 timestamp of when the error occurred", example = "2026-06-17T10:30:00")
    private LocalDateTime timestamp;

    @JsonProperty("path")
    @Schema(description = "Request path that caused the error", example = "/bfhl")
    private String path;
}
