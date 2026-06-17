package com.dypatil.bfhl.controller;

import com.dypatil.bfhl.dto.BfhlRequest;
import com.dypatil.bfhl.dto.BfhlResponse;
import com.dypatil.bfhl.dto.SummaryDto;
import com.dypatil.bfhl.filter.RequestLoggingFilter;
import com.dypatil.bfhl.service.BfhlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller-layer unit tests using MockMvc with mocked service.
 */
@WebMvcTest(
        controllers = BfhlController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = RequestLoggingFilter.class
        )
)
@DisplayName("BfhlController Unit Tests (MockMvc)")
class BfhlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BfhlService bfhlService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /bfhl returns 200 with correct response for valid input")
    void processBfhl_validInput_returns200() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(Arrays.asList("A", "1", "22", "$", "B", "7"))
                .build();

        BfhlResponse mockResponse = BfhlResponse.builder()
                .success(true)
                .requestId("REQ-1001")
                .oddNumbers(List.of("1", "7"))
                .evenNumbers(List.of("22"))
                .alphabets(List.of("A", "B"))
                .specialCharacters(List.of("$"))
                .sum("30")
                .largestNumber("22")
                .smallestNumber("1")
                .alphabetCount(2)
                .numberCount(3)
                .specialCharacterCount(1)
                .containsDuplicates(false)
                .processingTimeMs(10L)
                .summary(SummaryDto.builder()
                        .totalElementsReceived(6)
                        .validElementsProcessed(6)
                        .invalidElementsIgnored(0)
                        .build())
                .build();

        when(bfhlService.process(any(BfhlRequest.class), eq("REQ-1001"))).thenReturn(mockResponse);

        mockMvc.perform(post("/bfhl")
                        .header("X-Request-Id", "REQ-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.request_id").value("REQ-1001"))
                .andExpect(jsonPath("$.sum").value("30"))
                .andExpect(jsonPath("$.largest_number").value("22"))
                .andExpect(jsonPath("$.smallest_number").value("1"))
                .andExpect(jsonPath("$.alphabet_count").value(2))
                .andExpect(jsonPath("$.number_count").value(3))
                .andExpect(jsonPath("$.special_character_count").value(1))
                .andExpect(jsonPath("$.contains_duplicates").value(false));
    }

    @Test
    @DisplayName("POST /bfhl returns 400 when data field is null")
    void processBfhl_nullData_returns400() throws Exception {
        String body = "{\"data\": null}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /bfhl returns 400 for malformed JSON")
    void processBfhl_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl works without X-Request-Id header")
    void processBfhl_noRequestIdHeader_returns200() throws Exception {
        BfhlRequest request = BfhlRequest.builder()
                .data(List.of("1"))
                .build();

        BfhlResponse mockResponse = BfhlResponse.builder()
                .success(true)
                .requestId(null)
                .oddNumbers(List.of("1"))
                .evenNumbers(List.of())
                .alphabets(List.of())
                .specialCharacters(List.of())
                .sum("1")
                .largestNumber("1")
                .smallestNumber("1")
                .alphabetCount(0)
                .numberCount(1)
                .specialCharacterCount(0)
                .containsDuplicates(false)
                .processingTimeMs(5L)
                .summary(SummaryDto.builder()
                        .totalElementsReceived(1)
                        .validElementsProcessed(1)
                        .invalidElementsIgnored(0)
                        .build())
                .build();

        when(bfhlService.process(any(BfhlRequest.class), eq(null))).thenReturn(mockResponse);

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true));
    }

    @Test
    @DisplayName("POST /bfhl returns 400 for missing data field entirely")
    void processBfhl_missingDataField_returns400() throws Exception {
        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }
}
