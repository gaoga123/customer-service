package com.tpfintech.tpcuentas.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

// Configuro la clave criptogrÃ¡fica y los componentes para firmar y validar JWT.
@Configuration
public class JwtConfig {

    // Obtengo la clave desde una variable de configuraciÃ³n externa.
    @Bean
    public SecretKey jwtSecretKey(
            @Value("${app.security.jwt.secret:}") String secretoBase64) {

        if (secretoBase64 == null || secretoBase64.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar la variable app.security.jwt.secret.");
        }

        byte[] clave;

        try {
            clave = Base64.getDecoder().decode(secretoBase64);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "La clave JWT debe estar codificada en Base64.", e);
        }

        // Exijo al menos 256 bits para utilizar el algoritmo HS256.
        if (clave.length < 32) {
            throw new IllegalStateException(
                    "La clave JWT debe contener al menos 32 bytes.");
        }

        return new SecretKeySpec(clave, "HmacSHA256");
    }

    // Creo el componente encargado de firmar los tokens.
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecretKey)
        );
    }

    // Creo el componente encargado de verificar la firma de los tokens.
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {

        return NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}