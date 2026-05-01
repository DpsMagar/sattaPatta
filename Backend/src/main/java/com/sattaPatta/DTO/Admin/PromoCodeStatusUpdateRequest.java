package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PromoCodeStatusUpdateRequest {
    @NotNull
    private Boolean active;
}
