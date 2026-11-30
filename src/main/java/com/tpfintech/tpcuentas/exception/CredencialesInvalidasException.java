package com.tpfintech.tpcuentas.exception;

// Indico que las credenciales proporcionadas no son válidas.
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}