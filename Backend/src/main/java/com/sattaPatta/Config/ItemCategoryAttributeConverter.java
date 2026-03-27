package com.sattaPatta.Config;

import com.sattaPatta.Enums.ItemCategory;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ItemCategoryAttributeConverter implements AttributeConverter<ItemCategory, String> {

    @Override
    public String convertToDatabaseColumn(ItemCategory attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public ItemCategory convertToEntityAttribute(String dbData) {
        return ItemCategory.fromValue(dbData);
    }
}
