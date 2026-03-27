package com.sattaPatta.Enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemCategoryTest {

    @Test
    void acceptsEnumNameAndLabelVariants() {
        assertEquals(ItemCategory.SHOES, ItemCategory.fromValue("SHOES"));
        assertEquals(ItemCategory.SHOES, ItemCategory.fromValue("Shoes"));
        assertEquals(ItemCategory.SHOES, ItemCategory.fromValue("Shoe"));
        assertEquals(ItemCategory.SHOES, ItemCategory.fromValue(" shoe "));
        assertEquals(ItemCategory.TSHIRT, ItemCategory.fromValue("T-Shirt"));
        assertEquals(ItemCategory.TSHIRT, ItemCategory.fromValue("t shirt"));
    }

    @Test
    void returnsNullForBlankInput() {
        assertNull(ItemCategory.fromValue(null));
        assertNull(ItemCategory.fromValue("   "));
    }

    @Test
    void rejectsUnknownValues() {
        assertThrows(IllegalArgumentException.class, () -> ItemCategory.fromValue("Boot"));
    }
}
