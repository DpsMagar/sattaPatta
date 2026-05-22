package com.sattaPatta.DTO.Security;

import java.io.Serializable;

public record PendingOAuthUser(
        String provider,
        String providerId,
        String email,
        boolean emailVerified,
        String name
) implements Serializable {
}
