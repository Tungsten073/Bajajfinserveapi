package com.dypatil.bfhl.constants;

/**
 * Central constants used across the application.
 */
public final class AppConstants {

    private AppConstants() {
        // Utility class — no instantiation
    }

    public static final String HEADER_REQUEST_ID = "X-Request-Id";

    public static final int LARGE_PAYLOAD_THRESHOLD = 10_000;

    public static final String VOWELS = "AEIOUaeiou";

    public static final String REGEX_PURE_NUMBER = "^-?\\d+(\\.\\d+)?$";

    public static final String REGEX_PURE_ALPHA = "^[a-zA-Z]+$";

    public static final String REGEX_PURE_SPECIAL = "^[^a-zA-Z0-9\\s]+$";

    public static final String REGEX_ALPHANUMERIC_MIXED = "^(?=.*[a-zA-Z])(?=.*[0-9])[a-zA-Z0-9]+$";

    public static final String LOG_REQUEST_RECEIVED    = "Request received - requestId={}, dataSize={}";
    public static final String LOG_PROCESSING_STARTED  = "Processing started - requestId={}";
    public static final String LOG_PROCESSING_COMPLETE = "Processing completed - requestId={}, durationMs={}";
    public static final String LOG_ASYNC_TRIGGERED     = "Large payload detected ({} elements) - async processing triggered, correlationId={}";
    public static final String LOG_ERROR               = "Error during processing - requestId={}, error={}";
}
