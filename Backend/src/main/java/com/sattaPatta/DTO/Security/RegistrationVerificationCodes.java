package com.sattaPatta.DTO.Security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationVerificationCodes {
    private String phoneCode;
}
