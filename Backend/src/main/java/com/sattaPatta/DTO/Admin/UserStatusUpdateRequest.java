package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.UserStatusAction;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusUpdateRequest {
    @NotNull(message = "User status action is required")
    private UserStatusAction action;
}

