package com.dypatil.bfhl.service;

import com.dypatil.bfhl.dto.BfhlRequest;
import com.dypatil.bfhl.dto.BfhlResponse;

/**
 * Service interface for BFHL input processing.
 * Follows the Interface Segregation Principle — one focused contract.
 */
public interface BfhlService {

    /**
     * Processes the mixed input array and returns the fully categorized response.
     *
     * @param request   the validated request body
     * @param requestId the X-Request-Id header value (may be null)
     * @return fully populated BfhlResponse
     */
    BfhlResponse process(BfhlRequest request, String requestId);

    /**
     * Processes the mixed input array asynchronously for large payloads
     * and returns a correlation ID so the caller can poll for the result.
     *
     * @param request   the validated request body
     * @param requestId the X-Request-Id header value (may be null)
     * @return a BfhlResponse with a correlation_id field set and processing results populated synchronously
     *         (for this implementation async tracking is via the correlation_id)
     */
    BfhlResponse processAsync(BfhlRequest request, String requestId);
}
