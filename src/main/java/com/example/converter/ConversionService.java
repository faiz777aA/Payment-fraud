package com.example.converter;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ConversionService {
    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;
    private static final BigDecimal FIVE_NINTHS = new BigDecimal("5")
            .divide(new BigDecimal("9"), MATH_CONTEXT);
    private static final Map<String, Map<String, Unit>> UNITS = createUnits();

    public ConversionResponse convert(ConversionRequest request) {
        String category = normalize(request.category());
        Map<String, Unit> categoryUnits = UNITS.get(category);
        if (categoryUnits == null) {
            throw new IllegalArgumentException("Unsupported category: " + request.category());
        }

        String from = normalize(request.from());
        String to = normalize(request.to());
        Unit source = categoryUnits.get(from);
        Unit target = categoryUnits.get(to);
        if (source == null || target == null) {
            throw new IllegalArgumentException(
                    "Unsupported unit for " + category + ". Supported units: "
                            + String.join(", ", categoryUnits.keySet()));
        }

        BigDecimal baseValue = request.value().multiply(source.factor(), MATH_CONTEXT)
                .add(source.offset(), MATH_CONTEXT);
        if (category.equals("temperature") && baseValue.signum() < 0) {
            throw new IllegalArgumentException("Temperature cannot be below absolute zero");
        }

        BigDecimal result = baseValue.subtract(target.offset(), MATH_CONTEXT)
                .divide(target.factor(), MATH_CONTEXT);
        return new ConversionResponse(category, request.value(), from, clean(result), to);
    }

    public Map<String, List<String>> supportedUnits() {
        Map<String, List<String>> supported = new LinkedHashMap<>();
        UNITS.forEach((category, units) -> supported.put(category, List.copyOf(units.keySet())));
        return Collections.unmodifiableMap(supported);
    }

    private static Map<String, Map<String, Unit>> createUnits() {
        Map<String, Map<String, Unit>> all = new LinkedHashMap<>();
        all.put("length", units(
                "m", "1", "km", "1000", "cm", "0.01", "mm", "0.001",
                "mi", "1609.344", "yd", "0.9144", "ft", "0.3048", "in", "0.0254"));
        all.put("mass", units(
                "kg", "1", "g", "0.001", "mg", "0.000001",
                "lb", "0.45359237", "oz", "0.028349523125"));

        Map<String, Unit> temperatures = new LinkedHashMap<>();
        temperatures.put("c", new Unit(BigDecimal.ONE, new BigDecimal("273.15")));
        temperatures.put("f", new Unit(FIVE_NINTHS, new BigDecimal("459.67")
                .multiply(FIVE_NINTHS, MATH_CONTEXT)));
        temperatures.put("k", new Unit(BigDecimal.ONE, BigDecimal.ZERO));
        all.put("temperature", temperatures);
        return Collections.unmodifiableMap(all);
    }

    private static Map<String, Unit> units(String... definitions) {
        Map<String, Unit> units = new LinkedHashMap<>();
        for (int i = 0; i < definitions.length; i += 2) {
            units.put(definitions[i], new Unit(new BigDecimal(definitions[i + 1]), BigDecimal.ZERO));
        }
        return units;
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static BigDecimal clean(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }

    private record Unit(BigDecimal factor, BigDecimal offset) {}
}
