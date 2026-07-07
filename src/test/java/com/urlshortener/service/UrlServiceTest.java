package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.exception.ShortCodeAlreadyExistsException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.util.ShortCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private ShortCodeGenerator shortCodeGenerator;

    @InjectMocks
    private UrlService urlService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(urlService, "baseUrl", "http://localhost:8080");
        ReflectionTestUtils.setField(urlService, "shortCodeLength", 7);
        ReflectionTestUtils.setField(urlService, "defaultExpiryDays", 365);
    }

    @Test
    @DisplayName("Should create short URL with generated code")
    void shouldCreateShortUrlWithGeneratedCode() {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com/long-url")
                .build();

        when(shortCodeGenerator.generate(7)).thenReturn("abc1234");
        when(urlRepository.existsByShortCode("abc1234")).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(inv -> {
            Url url = inv.getArgument(0);
            url.setId(1L);
            url.setCreatedAt(Instant.now());
            return url;
        });

        UrlResponse response = urlService.createShortUrl(request, "127.0.0.1");

        assertThat(response.getShortCode()).isEqualTo("abc1234");
        assertThat(response.getOriginalUrl()).isEqualTo("https://www.example.com/long-url");
        assertThat(response.getShortUrl()).isEqualTo("http://localhost:8080/abc1234");
        verify(urlRepository).save(any(Url.class));
    }

    @Test
    @DisplayName("Should create short URL with custom alias")
    void shouldCreateShortUrlWithCustomAlias() {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com")
                .customAlias("mylink")
                .build();

        when(shortCodeGenerator.isValidShortCode("mylink")).thenReturn(true);
        when(urlRepository.existsByShortCode("mylink")).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(inv -> {
            Url url = inv.getArgument(0);
            url.setId(1L);
            url.setCreatedAt(Instant.now());
            return url;
        });

        UrlResponse response = urlService.createShortUrl(request, "127.0.0.1");

        assertThat(response.getShortCode()).isEqualTo("mylink");
    }

    @Test
    @DisplayName("Should throw exception for duplicate custom alias")
    void shouldThrowExceptionForDuplicateAlias() {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("https://www.example.com")
                .customAlias("existing")
                .build();

        when(shortCodeGenerator.isValidShortCode("existing")).thenReturn(true);
        when(urlRepository.existsByShortCode("existing")).thenReturn(true);

        assertThatThrownBy(() -> urlService.createShortUrl(request, "127.0.0.1"))
                .isInstanceOf(ShortCodeAlreadyExistsException.class);
    }

    @Test
    @DisplayName("Should throw exception for invalid URL")
    void shouldThrowExceptionForInvalidUrl() {
        CreateUrlRequest request = CreateUrlRequest.builder()
                .url("not-a-url")
                .build();

        assertThatThrownBy(() -> urlService.createShortUrl(request, "127.0.0.1"))
                .isInstanceOf(InvalidUrlException.class);
    }

    @Test
    @DisplayName("Should get original URL")
    void shouldGetOriginalUrl() {
        Url url = Url.builder()
                .id(1L)
                .shortCode("abc123")
                .originalUrl("https://www.example.com")
                .isActive(true)
                .build();

        when(urlRepository.findActiveUrl(eq("abc123"), any(Instant.class)))
                .thenReturn(Optional.of(url));

        String originalUrl = urlService.getOriginalUrl("abc123");

        assertThat(originalUrl).isEqualTo("https://www.example.com");
    }

    @Test
    @DisplayName("Should throw exception when URL not found")
    void shouldThrowExceptionWhenUrlNotFound() {
        when(urlRepository.findActiveUrl(eq("notfound"), any(Instant.class)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> urlService.getOriginalUrl("notfound"))
                .isInstanceOf(UrlNotFoundException.class);
    }

    @Test
    @DisplayName("Should delete URL")
    void shouldDeleteUrl() {
        Url url = Url.builder()
                .id(1L)
                .shortCode("abc123")
                .isActive(true)
                .build();

        when(urlRepository.findByShortCode("abc123")).thenReturn(Optional.of(url));
        when(urlRepository.save(any(Url.class))).thenReturn(url);

        urlService.deleteUrl("abc123");

        verify(urlRepository).save(argThat(u -> !u.getIsActive()));
    }
}
