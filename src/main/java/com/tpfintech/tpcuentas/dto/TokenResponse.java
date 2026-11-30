package com.tpfintech.tpcuentas.dto;

// Defino la información que devuelvo después de autenticar al usuario.
public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}