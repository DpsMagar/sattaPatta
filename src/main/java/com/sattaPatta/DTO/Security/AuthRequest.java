package com.sattaPatta.DTO.Security;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}
