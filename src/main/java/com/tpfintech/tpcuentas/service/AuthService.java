package com.tpfintech.tpcuentas.service;

import com.tpfintech.tpcuentas.dto.LoginRequest;
import com.tpfintech.tpcuentas.dto.RegistroRequest;
import com.tpfintech.tpcuentas.dto.TokenResponse;
import com.tpfintech.tpcuentas.exception.CredencialesInvalidasException;
import com.tpfintech.tpcuentas.exception.ReglaNegocioException;
import com.tpfintech.tpcuentas.exception.UsuarioInactivoException;
import com.tpfintech.tpcuentas.model.RolUsuario;
import com.tpfintech.tpcuentas.model.Usuario;
import com.tpfintech.tpcuentas.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

// Centralizo la lógica de registro y autenticación de usuarios.
@Service
@Transactional
public class AuthService {

    private static final String MENSAJE_CREDENCIALES_INVALIDAS =
            "El email o la contraseña son incorrectos.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Inyecto las dependencias necesarias para registrar y autenticar usuarios.
    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Registro usuarios nuevos con contraseña codificada y permisos básicos.
    public Usuario registrar(RegistroRequest request) {

        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ReglaNegocioException(
                    "Ya existe un usuario con ese email.");
        }

        if (usuarioRepository.existsByTelefono(request.telefono())) {
            throw new ReglaNegocioException(
                    "Ya existe un usuario con ese teléfono.");
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ReglaNegocioException(
                    "La contraseña no puede superar los 72 bytes en UTF-8.");
        }

        Usuario usuario = new Usuario(
                request.nombre(),
                request.apellido(),
                request.email(),
                request.telefono()
        );

        usuario.establecerPasswordHash(
                passwordEncoder.encode(request.password())
        );

        usuario.asignarRol(RolUsuario.USER);

        return usuarioRepository.save(usuario);
    }

    // Autentico al usuario y genero un JWT cuando las credenciales son válidas.
    @Transactional(readOnly = true)
    public TokenResponse autenticar(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new CredencialesInvalidasException(
                        MENSAJE_CREDENCIALES_INVALIDAS));

        String password = request.password();

        // Rechazo hashes inexistentes y contraseñas fuera del límite de BCrypt.
        if (usuario.getPasswordHash() == null
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new CredencialesInvalidasException(
                    MENSAJE_CREDENCIALES_INVALIDAS);
        }

        // Verifico la contraseña antes de informar el estado de la cuenta.
        if (!passwordEncoder.matches(password, usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException(
                    MENSAJE_CREDENCIALES_INVALIDAS);
        }

        if (!usuario.isActivo()) {
            throw new UsuarioInactivoException(
                    "La cuenta se encuentra deshabilitada.");
        }

        return jwtService.generarToken(usuario);
    }
}