package com.urlshortener.controller;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.service.UrlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlController.class)
class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UrlService urlService;

    @Test
    @DisplayName("Should create short URL successfully")
    void shouldCreateShortUrl() throws Exception {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com/very-long-url")
                .build();

        UrlResponse response = UrlResponse.builder()
                .shortCode("abc123")
                .shortUrl("http://localhost:8080/abc123")
                .originalUrl("https://www.example.com/very-long-url")
                .createdAt(Instant.now())
                .clickCount(0L)
                .isActive(true)
                .build();

        when(urlService.createShortUrl(any(CreateUrlRequest.class), anyString()))
                .thenReturn(response);

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("abc123"))
                .andExpect(jsonPath("$.originalUrl").value("https://www.example.com/very-long-url"));
    }

    @Test
    @DisplayName("Should return 400 for invalid URL")
    void shouldReturnBadRequestForInvalidUrl() throws Exception {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("not-a-valid-url")
                .build();

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should get URL details")
    void shouldGetUrlDetails() throws Exception {
        UrlResponse response = UrlResponse.builder()
                .shortCode("abc123")
                .shortUrl("http://localhost:8080/abc123")
                .originalUrl("https://www.example.com")
                .clickCount(10L)
                .build();

        when(urlService.getUrlDetails("abc123")).thenReturn(response);

        mockMvc.perform(get("/api/urls/abc123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("abc123"))
                .andExpect(jsonPath("$.clickCount").value(10));
    }

    @Test
    @DisplayName("Should delete URL")
    void shouldDeleteUrl() throws Exception {
        mockMvc.perform(delete("/api/urls/abc123"))
                .andExpect(status().isNoContent());
    }
}
