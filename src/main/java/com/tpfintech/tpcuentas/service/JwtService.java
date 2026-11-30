package com.tpfintech.tpcuentas.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.tpfintech.tpcuentas.dto.TokenResponse;
import com.tpfintech.tpcuentas.model.Usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

// Centralizo la generaciÃ³n de tokens JWT firmados.
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long duracionMinutos;

    // Inyecto el codificador y configuro la duraciÃ³n de los tokens.
    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.security.jwt.expiration-minutes:15}") long duracionMinutos) {

        if (duracionMinutos <= 0) {
            throw new IllegalArgumentException(
                    "La duraciÃ³n del token JWT debe ser mayor que cero.");
        }

        this.jwtEncoder = jwtEncoder;
        this.duracionMinutos = duracionMinutos;
    }

    // Genero un token firmado con la identidad y el rol del usuario.
    public TokenResponse generarToken(Usuario usuario) {

        Instant ahora = Instant.now();

        Instant vencimiento = ahora.plus(
                duracionMinutos,
                ChronoUnit.MINUTES
        );

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(ahora)
                .expiresAt(vencimiento)
                .subject(usuario.getId().toString())
                .claim("email", usuario.getEmail())
                .claim("roles", List.of(usuario.getRol().name()))
                .build();

        JwsHeader encabezado = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(encabezado, claims)
        ).getTokenValue();

        return new TokenResponse(
                token,
                "Bearer",
                ChronoUnit.SECONDS.between(ahora, vencimiento)
        );
    }
}