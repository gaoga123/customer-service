package com.tpfintech.tpcuentas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Defino las credenciales necesarias para iniciar sesión.
public record LoginRequest(

        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El formato del email no es válido.")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres.")
        String email,

        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(max = 72, message = "La contraseña no puede superar los 72 caracteres.")
        String password
) {
}