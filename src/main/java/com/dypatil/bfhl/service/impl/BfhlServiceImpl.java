package com.dypatil.bfhl.service.impl;

import com.dypatil.bfhl.constants.AppConstants;
import com.dypatil.bfhl.dto.BfhlRequest;
import com.dypatil.bfhl.dto.BfhlResponse;
import com.dypatil.bfhl.enums.TokenType;
import com.dypatil.bfhl.mapper.ResponseMapper;
import com.dypatil.bfhl.model.ProcessingResult;
import com.dypatil.bfhl.service.BfhlService;
import com.dypatil.bfhl.util.InputClassifier;
import com.dypatil.bfhl.util.NumericUtils;
import com.dypatil.bfhl.validation.InputValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestrates the BFHL processing pipeline by delegating each concern to a
 * focused private method. The class itself stays below 250 lines by keeping
 * all heavy logic in {@link InputClassifier}, {@link NumericUtils},
 * {@link InputValidator}, and {@link ResponseMapper}.
 *
 * Pipeline:
 *  1. filterInvalidValues()   — strip nulls, empty, whitespace
 *  2. removeDuplicates()      — detect and deduplicate
 *  3. classifyAndExtract()    — route each token by TokenType
 *  4. processNumbers()        — odd/even/sum/min/max/sorted
 *  5. processAlphabets()      — frequency/vowels/consonants/longest/shortest
 *  6. buildResult()           — assemble ProcessingResult
 *  7. ResponseMapper.toResponse() — convert to BfhlResponse DTO
 */
@Slf4j
@Service
public class BfhlServiceImpl implements BfhlService {

    @Override
    public BfhlResponse process(BfhlRequest request, String requestId) {
        long start = System.currentTimeMillis();
        int  dataSize = request.getData() == null ? 0 : request.getData().size();
        log.info(AppConstants.LOG_REQUEST_RECEIVED, requestId, dataSize);
        log.debug(AppConstants.LOG_PROCESSING_STARTED, requestId);

        ProcessingResult result = runPipeline(request);

        long duration = System.currentTimeMillis() - start;
        log.info(AppConstants.LOG_PROCESSING_COMPLETE, requestId, duration);
        return ResponseMapper.toResponse(result, requestId, duration, null);
    }

    @Override
    public BfhlResponse processAsync(BfhlRequest request, String requestId) {
        long   start         = System.currentTimeMillis();
        String correlationId = "ASYNC-" + UUID.randomUUID();
        int    dataSize      = request.getData() == null ? 0 : request.getData().size();
        log.warn(AppConstants.LOG_ASYNC_TRIGGERED, dataSize, correlationId);
        log.debug(AppConstants.LOG_PROCESSING_STARTED, requestId);

        ProcessingResult result = runPipeline(request);

        long duration = System.currentTimeMillis() - start;
        log.info(AppConstants.LOG_PROCESSING_COMPLETE, requestId, duration);
        return ResponseMapper.toResponse(result, requestId, duration, correlationId);
    }

    // =========================================================================
    // Pipeline orchestration
    // =========================================================================

    private ProcessingResult runPipeline(BfhlRequest request) {
        List<String> raw          = request.getData() == null ? Collections.emptyList() : request.getData();
        int          totalReceived = raw.size();

        List<String> valid            = filterInvalidValues(raw);
        boolean      containsDups     = InputValidator.hasDuplicates(valid);
        List<String> unique           = removeDuplicates(valid);

        ClassifiedBuckets buckets     = classifyAndExtract(unique);

        NumberStats  numStats         = processNumbers(buckets.numbers);
        AlphabetStats alphaStats      = processAlphabets(buckets.alphabeticTokens, buckets.individualLetters);

        return buildResult(
                totalReceived, valid.size(), unique.size(), containsDups,
                numStats, alphaStats, buckets.specialList
        );
    }

    // =========================================================================
    // Step 1 — Filter
    // =========================================================================

    private List<String> filterInvalidValues(List<String> raw) {
        return InputValidator.filterInvalid(raw);
    }

    // =========================================================================
    // Step 2 — Deduplicate
    // =========================================================================

    private List<String> removeDuplicates(List<String> valid) {
        return InputValidator.deduplicate(valid);
    }

    // =========================================================================
    // Step 3 — Classify and extract
    // =========================================================================

    private ClassifiedBuckets classifyAndExtract(List<String> unique) {
        List<BigDecimal> numbers          = new ArrayList<>();
        List<String>     alphabeticTokens = new ArrayList<>();
        List<String>     individualLetters = new ArrayList<>();
        List<String>     specialList      = new ArrayList<>();

        for (String token : unique) {
            TokenType type = InputValidator.classify(token);
            switch (type) {
                case NUMBER          -> extractNumber(token, numbers);
                case ALPHABET        -> extractAlphabet(token, alphabeticTokens, individualLetters);
                case SPECIAL_CHARACTER -> specialList.add(token);
                case ALPHANUMERIC    -> extractAlphanumeric(token, numbers, alphabeticTokens, individualLetters);
                default              -> { /* INVALID tokens already removed — defensive no-op */ }
            }
        }
        return new ClassifiedBuckets(numbers, alphabeticTokens, individualLetters, specialList);
    }

    private void extractNumber(String token, List<BigDecimal> numbers) {
        BigDecimal parsed = NumericUtils.safeParse(token);
        if (parsed != null) numbers.add(parsed);
    }

    private void extractAlphabet(String token,
                                  List<String> alphabeticTokens,
                                  List<String> individualLetters) {
        alphabeticTokens.add(token);
        for (char c : token.toCharArray()) {
            individualLetters.add(String.valueOf(c).toUpperCase());
        }
    }

    private void extractAlphanumeric(String token,
                                      List<BigDecimal> numbers,
                                      List<String> alphabeticTokens,
                                      List<String> individualLetters) {
        String digits = InputClassifier.extractDigits(token);
        if (!digits.isEmpty()) {
            BigDecimal parsed = NumericUtils.safeParse(digits);
            if (parsed != null) numbers.add(parsed);
        }
        String alphas = InputClassifier.extractAlphas(token);
        if (!alphas.isEmpty()) {
            extractAlphabet(alphas, alphabeticTokens, individualLetters);
        }
    }

    // =========================================================================
    // Step 4 — Process numbers
    // =========================================================================

    private NumberStats processNumbers(List<BigDecimal> numbers) {
        List<String> oddNumbers  = new ArrayList<>();
        List<String> evenNumbers = new ArrayList<>();

        for (BigDecimal n : numbers) {
            String formatted = InputClassifier.formatNumber(n);
            if      (NumericUtils.isOdd(n))  oddNumbers.add(formatted);
            else if (NumericUtils.isEven(n)) evenNumbers.add(formatted);
            // Decimals intentionally excluded from odd/even
        }

        BigDecimal sum      = numbers.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal largest  = numbers.stream().max(Comparator.naturalOrder()).orElse(null);
        BigDecimal smallest = numbers.stream().min(Comparator.naturalOrder()).orElse(null);

        List<String> sortedNumbers = numbers.stream()
                .sorted(Comparator.naturalOrder())
                .map(InputClassifier::formatNumber)
                .collect(Collectors.toList());

        return new NumberStats(oddNumbers, evenNumbers, numbers.size(),
                numbers.isEmpty() ? BigDecimal.ZERO : sum,
                largest, smallest, sortedNumbers);
    }

    // =========================================================================
    // Step 5 — Process alphabets
    // =========================================================================

    private AlphabetStats processAlphabets(List<String> alphabeticTokens,
                                            List<String> individualLetters) {
        Map<String, Integer> frequency = calculateFrequency(individualLetters);
        int[] vowelConsonant           = countVowelsAndConsonants(individualLetters);
        String longest                 = longestToken(alphabeticTokens);
        String shortest                = shortestToken(alphabeticTokens);

        return new AlphabetStats(
                new ArrayList<>(individualLetters),
                alphabeticTokens.isEmpty() ? 0 : individualLetters.size(),
                frequency,
                vowelConsonant[0],
                vowelConsonant[1],
                longest,
                shortest
        );
    }

    private Map<String, Integer> calculateFrequency(List<String> letters) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String letter : letters) {
            freq.merge(letter, 1, Integer::sum);
        }
        return new TreeMap<>(freq); // sorted alphabetically for deterministic output
    }

    private int[] countVowelsAndConsonants(List<String> letters) {
        int vowels = 0, consonants = 0;
        for (String letter : letters) {
            if (AppConstants.VOWELS.indexOf(letter.charAt(0)) >= 0) vowels++;
            else consonants++;
        }
        return new int[]{vowels, consonants};
    }

    private String longestToken(List<String> tokens) {
        return tokens.stream()
                .max(Comparator.comparingInt(String::length))
                .orElse(null);
    }

    private String shortestToken(List<String> tokens) {
        return tokens.stream()
                .min(Comparator.comparingInt(String::length))
                .orElse(null);
    }

    // =========================================================================
    // Step 6 — Build domain result
    // =========================================================================

    private ProcessingResult buildResult(
            int totalReceived, int validCount, int uniqueCount,
            boolean containsDups,
            NumberStats num, AlphabetStats alpha,
            List<String> specialList) {

        return ProcessingResult.builder()
                .oddNumbers(num.oddNumbers)
                .evenNumbers(num.evenNumbers)
                .alphabets(alpha.alphabets)
                .specialCharacters(specialList)
                .sum(num.sum)
                .largestNumber(num.largest)
                .smallestNumber(num.smallest)
                .alphabetCount(alpha.alphabetCount)
                .numberCount(num.count)
                .specialCharacterCount(specialList.size())
                .containsDuplicates(containsDups)
                .alphabetFrequency(alpha.frequency)
                .uniqueElementCount(uniqueCount)
                .sortedNumbers(num.sortedNumbers)
                .vowelCount(alpha.vowelCount)
                .consonantCount(alpha.consonantCount)
                .longestAlphabeticValue(alpha.longest)
                .shortestAlphabeticValue(alpha.shortest)
                .totalElementsReceived(totalReceived)
                .validElementsProcessed(validCount)
                .invalidElementsIgnored(totalReceived - validCount)
                .build();
    }

    // =========================================================================
    // Private value-holder records (Java 16+)
    // =========================================================================

    private record ClassifiedBuckets(
            List<BigDecimal> numbers,
            List<String> alphabeticTokens,
            List<String> individualLetters,
            List<String> specialList) {}

    private record NumberStats(
            List<String> oddNumbers,
            List<String> evenNumbers,
            int count,
            BigDecimal sum,
            BigDecimal largest,
            BigDecimal smallest,
            List<String> sortedNumbers) {}

    private record AlphabetStats(
            List<String> alphabets,
            int alphabetCount,
            Map<String, Integer> frequency,
            int vowelCount,
            int consonantCount,
            String longest,
            String shortest) {}
}
