package com.dypatil.bfhl.enums;

/**
 * Enumerates the possible token classifications for an input element.
 * Replaces all string-literal type checks throughout the codebase.
 */
public enum TokenType {

    /** A pure integer, negative integer, or decimal number. e.g. "1", "-10", "25.5" */
    NUMBER,

    /** A string containing only alphabetic characters. e.g. "A", "Test" */
    ALPHABET,

    /** A string containing only non-alphanumeric, non-whitespace characters. e.g. "$", "#" */
    SPECIAL_CHARACTER,

    /** A string mixing letters and digits with no special characters. e.g. "A1B2", "Test123" */
    ALPHANUMERIC,

    /** A null, empty, or whitespace-only token — filtered out before processing. */
    INVALID
}
