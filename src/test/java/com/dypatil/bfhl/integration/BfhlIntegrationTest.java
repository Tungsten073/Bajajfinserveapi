package com.dypatil.bfhl.integration;

import com.dypatil.bfhl.BfhlApplication;
import com.dypatil.bfhl.dto.BfhlRequest;
import com.dypatil.bfhl.dto.BfhlResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full integration tests — loads the complete Spring context and exercises
 * the real service layer end-to-end without mocking.
 */
@SpringBootTest(classes = BfhlApplication.class, webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@DisplayName("BFHL Integration Tests")
class BfhlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Example 1 from PDF — basic mixed input end-to-end")
    void example1_endToEnd() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("A", "1", "22", "$", "B", "7"))
                .build();

        MvcResult result = mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.request_id").value("REQ-1001"))
                .andExpect(jsonPath("$.sum").value("30"))
                .andExpect(jsonPath("$.largest_number").value("22"))
                .andExpect(jsonPath("$.smallest_number").value("1"))
                .andExpect(jsonPath("$.alphabet_count").value(2))
                .andExpect(jsonPath("$.number_count").value(3))
                .andExpect(jsonPath("$.special_character_count").value(1))
                .andExpect(jsonPath("$.contains_duplicates").value(false))
                .andReturn();

        BfhlResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), BfhlResponse.class);

        assertThat(response.getOddNumbers()).containsExactlyInAnyOrder("1", "7");
        assertThat(response.getEvenNumbers()).containsExactlyInAnyOrder("22");
        assertThat(response.getAlphabets()).containsExactlyInAnyOrder("A", "B");
        assertThat(response.getSpecialCharacters()).containsExactlyInAnyOrder("$");
        assertThat(response.getProcessingTimeMs()).isGreaterThanOrEqualTo(0);
        assertThat(response.getSummary()).isNotNull();
        assertThat(response.getSummary().getTotalElementsReceived()).isEqualTo(6);
    }

    @Test
    @DisplayName("Example 3 from PDF — duplicates and invalid entries")
    void example3_duplicatesAndInvalid() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("10", "10", "A", "A", "", null, "&", "5"))
                .build();

        MvcResult result = mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contains_duplicates").value(true))
                .andExpect(jsonPath("$.sum").value("15"))
                .andReturn();

        BfhlResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), BfhlResponse.class);

        assertThat(response.getUniqueElementCount()).isEqualTo(4);
        assertThat(response.getSummary().getInvalidElementsIgnored()).isEqualTo(2);
        assertThat(response.getSummary().getTotalElementsReceived()).isEqualTo(8);
    }

    @Test
    @DisplayName("Example 4 from PDF — negative numbers and decimals")
    void example4_negativeAndDecimal() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("-10", "25.5", "-100.75", "B", "@", "5", "A9"))
                .build();

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1004")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.largest_number").value("25.5"))
                .andExpect(jsonPath("$.smallest_number").value("-100.75"))
                .andExpect(jsonPath("$.contains_duplicates").value(false));
    }

    @Test
    @DisplayName("Invalid request — missing data field returns 400")
    void invalidRequest_missingData_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Invalid request — null data field returns 400")
    void invalidRequest_nullData_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("Invalid request — malformed JSON returns 400")
    void invalidRequest_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ bad json !!!"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("Response always includes processing_time_ms >= 0")
    void processingTimeMsPresent() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("1", "A"))
                .build();

        MvcResult result = mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        BfhlResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), BfhlResponse.class);
        assertThat(response.getProcessingTimeMs()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Alphabet frequency map is populated correctly")
    void alphabetFrequencyPopulated() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("ABC", "AB"))
                .build();

        MvcResult result = mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alphabet_frequency.A").value(2))
                .andExpect(jsonPath("$.alphabet_frequency.B").value(2))
                .andExpect(jsonPath("$.alphabet_frequency.C").value(1))
                .andReturn();
    }

    @Test
    @DisplayName("sorted_numbers are returned in ascending order")
    void sortedNumbersAscending() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("100", "1", "50", "-20"))
                .build();

        MvcResult result = mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        BfhlResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), BfhlResponse.class);
        List<String> sorted = response.getSortedNumbers();
        assertThat(sorted).containsExactly("-20", "1", "50", "100");
    }

    @Test
    @DisplayName("Large payload — response contains correlation_id when data > threshold")
    void largePayload_containsCorrelationId() throws Exception {
        // Build a list of 10001 elements to trigger async threshold
        List<String> largeData = new java.util.ArrayList<>();
        for (int i = 0; i < 10001; i++) {
            largeData.add(String.valueOf(i));
        }
        BfhlRequest request = BfhlRequest.builder().data(largeData).build();

        MvcResult result = mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-LARGE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        BfhlResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), BfhlResponse.class);
        assertThat(response.getCorrelationId()).isNotNull();
        assertThat(response.getCorrelationId()).startsWith("ASYNC-");
    }

    @Test
    @DisplayName("vowel_count and consonant_count are present in response")
    void vowelAndConsonantCountPresent() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("AEIOU", "BCD"))
                .build();

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vowel_count").value(5))
                .andExpect(jsonPath("$.consonant_count").value(3));
    }
}
