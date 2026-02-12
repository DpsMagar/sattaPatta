package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.UserStatusAction;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusUpdateRequest {
    @NotNull
    private UserStatusAction action;
}

