package com.sattaPatta.Config;

import com.sattaPatta.Enums.ItemCategory;
import org.springframework.core.convert.converter.Converter;

public class ItemCategoryConverter implements Converter<String, ItemCategory> {

    @Override
    public ItemCategory convert(String source) {
        return ItemCategory.fromValue(source);
    }
}
