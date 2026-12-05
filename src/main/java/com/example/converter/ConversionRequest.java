package com.example.converter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ConversionRequest(
        @NotBlank String category,
        @NotNull BigDecimal value,
        @NotBlank String from,
        @NotBlank String to
) {}
