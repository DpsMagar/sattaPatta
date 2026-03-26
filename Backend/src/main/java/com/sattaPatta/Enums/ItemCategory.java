package com.sattaPatta.Enums;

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
}
