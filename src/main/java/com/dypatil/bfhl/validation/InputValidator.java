package com.dypatil.bfhl.validation;

import com.dypatil.bfhl.enums.TokenType;
import com.dypatil.bfhl.util.InputClassifier;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Stateless validator that performs all input-level validation and sanitisation.
 * Separates validation concerns away from the service and controller layers.
 */
public final class InputValidator {

    private InputValidator() {
        // Utility class — no instantiation
    }

    /**
     * Filters out null, empty, and whitespace-only tokens from the raw list.
     *
     * @param rawTokens the original input list (may contain nulls)
     * @return a new list containing only non-blank tokens, preserving order
     */
    public static List<String> filterInvalid(List<String> rawTokens) {
        if (rawTokens == null) {
            return new ArrayList<>();
        }
        return rawTokens.stream()
                .filter(token -> !InputClassifier.isInvalid(token))
                .collect(Collectors.toList());
    }

    /**
     * Detects whether the list contains any duplicate values.
     * Must be called BEFORE deduplication.
     *
     * @param tokens list of valid (non-blank) tokens
     * @return true if at least one token appears more than once
     */
    public static boolean hasDuplicates(List<String> tokens) {
        Set<String> seen = new LinkedHashSet<>();
        for (String token : tokens) {
            if (!seen.add(token)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes duplicate values while preserving insertion order.
     *
     * @param tokens list of valid tokens (may contain duplicates)
     * @return a new ordered list with duplicates removed
     */
    public static List<String> deduplicate(List<String> tokens) {
        return new ArrayList<>(new LinkedHashSet<>(tokens));
    }

    /**
     * Classifies a single token into its {@link TokenType}.
     *
     * @param token a non-null, non-blank token
     * @return the corresponding TokenType
     */
    public static TokenType classify(String token) {
        if (InputClassifier.isInvalid(token))          return TokenType.INVALID;
        if (InputClassifier.isPureNumber(token))        return TokenType.NUMBER;
        if (InputClassifier.isPureAlpha(token))         return TokenType.ALPHABET;
        if (InputClassifier.isPureSpecial(token))       return TokenType.SPECIAL_CHARACTER;
        if (InputClassifier.isAlphanumericMixed(token)) return TokenType.ALPHANUMERIC;
        return TokenType.INVALID;
    }
}
