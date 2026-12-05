package com.example.converter;

import java.math.BigDecimal;

public record ConversionResponse(
        String category,
        BigDecimal value,
        String from,
        BigDecimal result,
        String to
) {}
