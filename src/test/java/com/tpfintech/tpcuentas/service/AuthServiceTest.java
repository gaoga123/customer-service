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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Verifico las reglas de registro y autenticación sin acceder a MySQL.
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registrarConDatosValidosGuardaUsuarioConPasswordCodificadaYRolUser() {

        RegistroRequest request = new RegistroRequest(
                "Juan", "Perez", "juan@example.com", "1112345678", "Password123");

        when(usuarioRepository.existsByEmail(request.email())).thenReturn(false);
        when(usuarioRepository.existsByTelefono(request.telefono())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("$2a$10$hashDePrueba");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = authService.registrar(request);

        assertEquals("juan@example.com", resultado.getEmail());
        assertEquals("1112345678", resultado.getTelefono());
        assertEquals("$2a$10$hashDePrueba", resultado.getPasswordHash());
        assertEquals(RolUsuario.USER, resultado.getRol());
        assertTrue(resultado.isActivo());

        verify(passwordEncoder).encode(request.password());
        verify(usuarioRepository).save(resultado);
    }

    @Test
    void registrarConEmailExistenteLanzaExcepcion() {

        RegistroRequest request = new RegistroRequest(
                "Juan", "Perez", "juan@example.com", "1112345678", "Password123");

        when(usuarioRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(
                ReglaNegocioException.class,
                () -> authService.registrar(request)
        );

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(any(String.class));
    }

    @Test
    void registrarConTelefonoExistenteLanzaExcepcion() {

        RegistroRequest request = new RegistroRequest(
                "Juan", "Perez", "juan@example.com", "1112345678", "Password123");

        when(usuarioRepository.existsByEmail(request.email())).thenReturn(false);
        when(usuarioRepository.existsByTelefono(request.telefono())).thenReturn(true);

        assertThrows(
                ReglaNegocioException.class,
                () -> authService.registrar(request)
        );

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(any(String.class));
    }

    @Test
    void registrarConPasswordSuperiorA72BytesLanzaExcepcion() {

        String password = "a".repeat(73);

        RegistroRequest request = new RegistroRequest(
                "Juan", "Perez", "juan@example.com", "1112345678", password);

        when(usuarioRepository.existsByEmail(request.email())).thenReturn(false);
        when(usuarioRepository.existsByTelefono(request.telefono())).thenReturn(false);

        assertThrows(
                ReglaNegocioException.class,
                () -> authService.registrar(request)
        );

        verify(passwordEncoder, never()).encode(any(String.class));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void autenticarConCredencialesValidasDevuelveToken() {

        Usuario usuario = new Usuario(
                "Juan", "Perez", "juan@example.com", "1112345678");
        usuario.establecerPasswordHash("$2a$10$hashDePrueba");

        LoginRequest request = new LoginRequest(
                "juan@example.com", "Password123");

        TokenResponse tokenEsperado = new TokenResponse(
                "jwt-de-prueba", "Bearer", 900);

        when(usuarioRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches(request.password(), usuario.getPasswordHash()))
                .thenReturn(true);
        when(jwtService.generarToken(usuario)).thenReturn(tokenEsperado);

        TokenResponse resultado = authService.autenticar(request);

        assertNotNull(resultado);
        assertEquals(tokenEsperado, resultado);
        verify(jwtService).generarToken(usuario);
    }

    @Test
    void autenticarConEmailInexistenteLanzaExcepcion() {

        LoginRequest request = new LoginRequest(
                "desconocido@example.com", "Password123");

        when(usuarioRepository.findByEmail(request.email()))
                .thenReturn(Optional.empty());

        assertThrows(
                CredencialesInvalidasException.class,
                () -> authService.autenticar(request)
        );

        verify(passwordEncoder, never()).matches(any(String.class), any(String.class));
        verify(jwtService, never()).generarToken(any(Usuario.class));
    }

    @Test
    void autenticarConPasswordIncorrectaLanzaExcepcion() {

        Usuario usuario = new Usuario(
                "Juan", "Perez", "juan@example.com", "1112345678");
        usuario.establecerPasswordHash("$2a$10$hashDePrueba");

        LoginRequest request = new LoginRequest(
                "juan@example.com", "PasswordIncorrecta");

        when(usuarioRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches(request.password(), usuario.getPasswordHash()))
                .thenReturn(false);

        assertThrows(
                CredencialesInvalidasException.class,
                () -> authService.autenticar(request)
        );

        verify(jwtService, never()).generarToken(any(Usuario.class));
    }

    @Test
    void autenticarConUsuarioInactivoLanzaExcepcion() {

        Usuario usuario = new Usuario(
                "Juan", "Perez", "juan@example.com", "1112345678");
        usuario.establecerPasswordHash("$2a$10$hashDePrueba");
        usuario.desactivar();

        LoginRequest request = new LoginRequest(
                "juan@example.com", "Password123");

        when(usuarioRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches(request.password(), usuario.getPasswordHash()))
                .thenReturn(true);

        assertThrows(
                UsuarioInactivoException.class,
                () -> authService.autenticar(request)
        );

        verify(jwtService, never()).generarToken(any(Usuario.class));
    }

    @Test
    void autenticarConUsuarioSinPasswordRegistradaLanzaExcepcion() {

        Usuario usuario = new Usuario(
                "Juan", "Perez", "juan@example.com", "1112345678");

        LoginRequest request = new LoginRequest(
                "juan@example.com", "Password123");

        when(usuarioRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                CredencialesInvalidasException.class,
                () -> authService.autenticar(request)
        );

        verify(passwordEncoder, never()).matches(any(String.class), any(String.class));
        verify(jwtService, never()).generarToken(any(Usuario.class));
    }

    @Test
    void autenticarConPasswordSuperiorA72BytesLanzaExcepcion() {

        Usuario usuario = new Usuario(
                "Juan", "Perez", "juan@example.com", "1112345678");
        usuario.establecerPasswordHash("$2a$10$hashDePrueba");

        LoginRequest request = new LoginRequest(
                "juan@example.com", "a".repeat(73));

        when(usuarioRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                CredencialesInvalidasException.class,
                () -> authService.autenticar(request)
        );

        verify(passwordEncoder, never()).matches(any(String.class), any(String.class));
        verify(jwtService, never()).generarToken(any(Usuario.class));
    }
}