package com.sigap.backend.Auth.Exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("El correo ya está registrado");
    }
}