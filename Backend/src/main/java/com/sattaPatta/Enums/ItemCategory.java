package com.sattaPatta.Enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;
import java.util.Locale;

public enum ItemCategory {
    JACKET,
    SHOES,
    PANTS,
    SHIRT,
    TSHIRT,
    SWEATER,
    DRESS,
    SKIRT,
    ACCESSORY,
    OTHER;

    public String getLabel() {
        return switch (this) {
            case JACKET -> "Jacket";
            case SHOES -> "Shoes";
            case PANTS -> "Pants";
            case SHIRT -> "Shirt";
            case TSHIRT -> "T-Shirt";
            case SWEATER -> "Sweater";
            case DRESS -> "Dress";
            case SKIRT -> "Skirt";
            case ACCESSORY -> "Accessory";
            case OTHER -> "Other";
        };
    }

    @JsonCreator
    public static ItemCategory fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = normalize(value);
        return Arrays.stream(values())
                .filter(category -> matches(normalized, category))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No enum constant " + ItemCategory.class.getName() + "." + value));
    }

    private static boolean matches(String normalized, ItemCategory category) {
        if (normalize(category.name()).equals(normalized)) {
            return true;
        }
        if (normalize(category.getLabel()).equals(normalized)) {
            return true;
        }

        return category == SHOES && "SHOE".equals(normalized);
    }

    private static String normalize(String value) {
        return value.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);
    }
}
