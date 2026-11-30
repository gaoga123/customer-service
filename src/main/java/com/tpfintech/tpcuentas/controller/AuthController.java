package com.tpfintech.tpcuentas.controller;

import com.tpfintech.tpcuentas.dto.LoginRequest;
import com.tpfintech.tpcuentas.dto.RegistroRequest;
import com.tpfintech.tpcuentas.dto.TokenResponse;
import com.tpfintech.tpcuentas.dto.UsuarioResponse;
import com.tpfintech.tpcuentas.model.Usuario;
import com.tpfintech.tpcuentas.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Expongo los endpoints públicos relacionados con la autenticación.
@Tag(name = "Autenticación", description = "Registro e inicio de sesión de usuarios.")
@RestController
@RequestMapping(value = "/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final AuthService authService;

    // Inyecto el servicio encargado de gestionar las credenciales.
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Registro un usuario nuevo y devuelvo únicamente sus datos públicos.
    @Operation(
            summary = "Registrar un usuario",
            description = "Registra un usuario con contraseña protegida mediante BCrypt y rol USER."
    )
    @PostMapping(value = "/registro", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegistroRequest request) {

        Usuario usuario = authService.registrar(request);

        UsuarioResponse respuesta = convertir(usuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // Autentico al usuario y devuelvo el token de acceso.
    @Operation(
            summary = "Iniciar sesión",
            description = "Valida las credenciales y genera un token JWT de acceso."
    )
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> autenticar(
            @Valid @RequestBody LoginRequest request) {

        TokenResponse respuesta = authService.autenticar(request);

        return ResponseEntity.ok(respuesta);
    }

    // Transformo la entidad en un DTO que nunca expone información sensible.
    private UsuarioResponse convertir(Usuario usuario) {

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getFechaAlta(),
                usuario.isActivo()
        );
    }
}