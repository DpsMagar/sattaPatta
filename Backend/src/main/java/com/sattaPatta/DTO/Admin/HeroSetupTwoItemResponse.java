package com.sattaPatta.DTO.Admin;

import lombok.Getter;

@Getter
public class HeroSetupTwoItemResponse {
    private final Long id;
    private final Integer displayOrder;
    private final String header;
    private final String subHeader;
    private final String image;

    public HeroSetupTwoItemResponse(Long id, Integer displayOrder, String header, String subHeader, String image) {
        this.id = id;
        this.displayOrder = displayOrder;
        this.header = header;
        this.subHeader = subHeader;
        this.image = image;
    }
}
