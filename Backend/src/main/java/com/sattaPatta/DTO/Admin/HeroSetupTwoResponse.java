package com.sattaPatta.DTO.Admin;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class HeroSetupTwoResponse {
    private List<HeroSetupTwoItemResponse> items;
}
