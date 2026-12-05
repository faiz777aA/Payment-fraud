package com.example.converter;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversionServiceTest {
    private final ConversionService service = new ConversionService();

    @Test
    void convertsLengthUnits() {
        ConversionResponse response = service.convert(
                new ConversionRequest("length", new BigDecimal("1"), "km", "m"));

        assertThat(response.result()).isEqualByComparingTo("1000");
    }

    @Test
    void convertsTemperatureUnits() {
        ConversionResponse response = service.convert(
                new ConversionRequest("temperature", new BigDecimal("32"), "F", "C"));

        assertThat(response.result()).isEqualByComparingTo("0");
    }

    @Test
    void rejectsUnsupportedUnits() {
        assertThatThrownBy(() -> service.convert(
                new ConversionRequest("length", BigDecimal.ONE, "kg", "m")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported unit");
    }

    @Test
    void rejectsTemperaturesBelowAbsoluteZero() {
        assertThatThrownBy(() -> service.convert(
                new ConversionRequest("temperature", new BigDecimal("-274"), "C", "K")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("absolute zero");
    }
}
