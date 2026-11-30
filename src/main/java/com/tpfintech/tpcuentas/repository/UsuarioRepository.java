package com.tpfintech.tpcuentas.repository;

import com.tpfintech.tpcuentas.model.RolUsuario;
import com.tpfintech.tpcuentas.model.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Delego el acceso a los datos en Spring Data JPA.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busco un usuario por su email para los procesos de autenticación.
    Optional<Usuario> findByEmail(String email);

    // Verifico si el email ya está registrado.
    boolean existsByEmail(String email);

    // Verifico si el teléfono ya está registrado.
    boolean existsByTelefono(String telefono);

    // Compruebo si ya existe un usuario con un rol determinado.
    boolean existsByRol(RolUsuario rol);
}