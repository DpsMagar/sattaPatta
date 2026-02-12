package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.AccountStatus;
import com.sattaPatta.Enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserListing {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private AccountStatus status;
    private Integer tokens;
    private LocalDateTime registeredAt;
}
