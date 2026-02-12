package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.AccountStatus;
import com.sattaPatta.Enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private AccountStatus status;
    private Integer tokens;
    private LocalDateTime registeredAt;
}

