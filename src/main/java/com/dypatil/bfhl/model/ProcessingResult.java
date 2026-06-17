package com.dypatil.bfhl.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Internal domain model that holds all intermediate and final processing results.
 * This is an internal model — never serialised directly to the HTTP response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessingResult {

    private List<String> oddNumbers;
    private List<String> evenNumbers;
    private List<String> alphabets;
    private List<String> specialCharacters;
    private BigDecimal sum;
    private BigDecimal largestNumber;
    private BigDecimal smallestNumber;
    private int alphabetCount;
    private int numberCount;
    private int specialCharacterCount;
    private boolean containsDuplicates;
    private Map<String, Integer> alphabetFrequency;
    private int uniqueElementCount;
    private List<String> sortedNumbers;
    private int vowelCount;
    private int consonantCount;
    private String longestAlphabeticValue;
    private String shortestAlphabeticValue;
    private int totalElementsReceived;
    private int validElementsProcessed;
    private int invalidElementsIgnored;
}
