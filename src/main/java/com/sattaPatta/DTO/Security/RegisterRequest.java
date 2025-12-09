package com.sattaPatta.DTO.Security;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String phone;
    private String password;
    private String confirmPassword;
}
