package com.tpfintech.tpcuentas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

// Defino las reglas de seguridad y los permisos de acceso de la API.
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // Convierto los roles incluidos en el JWT en autoridades de Spring Security.
    @Bean
    public Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter() {

        return jwt -> {
            List<String> roles = jwt.getClaimAsStringList("roles");

            Collection<org.springframework.security.core.GrantedAuthority> autoridades =
                    roles == null
                            ? List.of()
                            : roles.stream()
                                    .map(rol -> new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                            "ROLE_" + rol))
                                    .collect(Collectors.toList());

            return new JwtAuthenticationToken(jwt, autoridades);
        };
    }

    // Defino los permisos y valido los tokens JWT de las peticiones protegidas.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter)
            throws Exception {

        http
                // Desactivo CSRF porque la API utilizará autenticación sin sesiones.
                .csrf(AbstractHttpConfigurer::disable)

                // Defino qué endpoints pueden utilizarse sin autenticación.
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(
                                "/auth/registro",
                                "/auth/login",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/actuator/health"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                // Evito que Spring Security cree sesiones HTTP.
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Configuro Spring Security para validar tokens JWT.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter)
                        )
                )

                // Desactivo los mecanismos de autenticación predeterminados.
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable);

        return http.build();
    }
}