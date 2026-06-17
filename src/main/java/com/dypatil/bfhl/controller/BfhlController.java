package com.dypatil.bfhl.controller;

import com.dypatil.bfhl.constants.AppConstants;
import com.dypatil.bfhl.dto.BfhlRequest;
import com.dypatil.bfhl.dto.BfhlResponse;
import com.dypatil.bfhl.dto.ErrorResponse;
import com.dypatil.bfhl.service.BfhlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for the BFHL endpoint.
 * Handles POST /bfhl with optional X-Request-Id header.
 * Automatically routes to async processing for large payloads (>10,000 elements).
 */
@Slf4j
@RestController
@RequestMapping("/bfhl")
@RequiredArgsConstructor
@Tag(name = "BFHL API", description = "D.Y.Patil Campus Hiring — Mixed array processing endpoint")
public class BfhlController {

    private final BfhlService bfhlService;

    @Value("${bfhl.async.large-payload-threshold:10000}")
    private int largePayloadThreshold;

    @Operation(
            summary = "Process a mixed input array",
            description = "Accepts a JSON array of mixed values (numbers, alphabets, special characters, " +
                    "alphanumeric strings) and returns categorized, analyzed data. " +
                    "Null, empty, and whitespace-only values are automatically ignored. " +
                    "Duplicates are removed before processing. " +
                    "For payloads exceeding 10,000 elements, async processing is used and a correlation_id is returned."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully processed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BfhlResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body or validation failure",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<BfhlResponse> processBfhl(
            @Parameter(
                    description = "Optional request correlation identifier echoed back in the response",
                    example = "REQ-1001"
            )
            @RequestHeader(value = AppConstants.HEADER_REQUEST_ID, required = false) String requestId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Mixed input array to process",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BfhlRequest.class))
            )
            @Valid @RequestBody BfhlRequest request
    ) {
        int dataSize = request.getData() == null ? 0 : request.getData().size();

        BfhlResponse response;
        if (dataSize > largePayloadThreshold) {
            log.info("Large payload detected ({} elements), routing to async processor", dataSize);
            response = bfhlService.processAsync(request, requestId);
        } else {
            response = bfhlService.process(request, requestId);
        }

        return ResponseEntity.ok(response);
    }
}
