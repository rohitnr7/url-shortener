package com.urlshortener.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import static org.assertj.core.api.Assertions.assertThat;

class ShortCodeGeneratorTest {

    private final ShortCodeGenerator generator = new ShortCodeGenerator();

    @Test
    @DisplayName("Should generate code of specified length")
    void shouldGenerateCodeOfSpecifiedLength() {
        String code = generator.generate(7);
        assertThat(code).hasSize(7);
    }

    @RepeatedTest(10)
    @DisplayName("Should generate unique codes")
    void shouldGenerateUniqueCodes() {
        String code1 = generator.generate(7);
        String code2 = generator.generate(7);
        assertThat(code1).isNotEqualTo(code2);
    }

    @Test
    @DisplayName("Should generate alphanumeric codes only")
    void shouldGenerateAlphanumericCodes() {
        String code = generator.generate(100);
        assertThat(code).matches("[a-zA-Z0-9]+");
    }

    @Test
    @DisplayName("Should validate correct short code")
    void shouldValidateCorrectShortCode() {
        assertThat(generator.isValidShortCode("abc123")).isTrue();
        assertThat(generator.isValidShortCode("ABC123")).isTrue();
        assertThat(generator.isValidShortCode("a1B2c3")).isTrue();
    }

    @Test
    @DisplayName("Should reject invalid short codes")
    void shouldRejectInvalidShortCodes() {
        assertThat(generator.isValidShortCode(null)).isFalse();
        assertThat(generator.isValidShortCode("")).isFalse();
        assertThat(generator.isValidShortCode("abc-123")).isFalse();
        assertThat(generator.isValidShortCode("abc_123")).isFalse();
        assertThat(generator.isValidShortCode("abc 123")).isFalse();
    }
}
