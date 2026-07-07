package com.urlshortener.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urlshortener.config.TestConfig;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@org.springframework.context.annotation.Import(TestConfig.class)
class UrlShortenerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UrlRepository urlRepository;

    @BeforeEach
    void setUp() {
        urlRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create and retrieve short URL - full flow")
    void shouldCreateAndRetrieveShortUrl() throws Exception {
        // Create short URL
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com/test-page")
                .build();

        MvcResult createResult = mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").isNotEmpty())
                .andExpect(jsonPath("$.originalUrl").value("https://www.example.com/test-page"))
                .andReturn();

        String shortCode = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("shortCode").asText();

        // Verify URL is in database
        Url savedUrl = urlRepository.findByShortCode(shortCode).orElseThrow();
        assertThat(savedUrl.getOriginalUrl()).isEqualTo("https://www.example.com/test-page");
        assertThat(savedUrl.getIsActive()).isTrue();

        // Get URL details
        mockMvc.perform(get("/api/urls/" + shortCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value(shortCode))
                .andExpect(jsonPath("$.clickCount").value(0));
    }

    @Test
    @DisplayName("Should create short URL with custom alias")
    void shouldCreateWithCustomAlias() throws Exception {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com")
                .customAlias("myalias")
                .build();

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("myalias"));

        // Verify custom alias is used
        assertThat(urlRepository.existsByShortCode("myalias")).isTrue();
    }

    @Test
    @DisplayName("Should reject duplicate custom alias")
    void shouldRejectDuplicateAlias() throws Exception {
        // Create first URL
        CreateUrlRequest request1 = CreateUrlRequest.builder()
                .url("https://www.example1.com")
                .customAlias("duplicate")
                .build();

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        // Try to create second with same alias
        CreateUrlRequest request2 = CreateUrlRequest.builder()
                .url("https://www.example2.com")
                .customAlias("duplicate")
                .build();

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 404 for non-existent short code")
    void shouldReturn404ForNonExistent() throws Exception {
        mockMvc.perform(get("/api/urls/nonexistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should delete (deactivate) URL")
    void shouldDeleteUrl() throws Exception {
        // Create URL first
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com")
                .customAlias("todelete")
                .build();

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Delete it
        mockMvc.perform(delete("/api/urls/todelete"))
                .andExpect(status().isNoContent());

        // Verify it's deactivated
        Url url = urlRepository.findByShortCode("todelete").orElseThrow();
        assertThat(url.getIsActive()).isFalse();
    }

    @Test
    @DisplayName("Should reject invalid URL")
    void shouldRejectInvalidUrl() throws Exception {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("not-a-valid-url")
                .build();

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Health check should return UP")
    void healthCheckShouldReturnUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Liveness check should return alive")
    void livenessCheckShouldReturnAlive() throws Exception {
        mockMvc.perform(get("/api/health/live"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alive").value(true));
    }
}
