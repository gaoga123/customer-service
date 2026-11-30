package com.tpfintech.tpcuentas.exception;

// Indico que el usuario tiene su cuenta deshabilitada.
public class UsuarioInactivoException extends RuntimeException {

    public UsuarioInactivoException(String mensaje) {
        super(mensaje);
    }
}