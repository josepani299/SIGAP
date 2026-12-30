package com.sigap.backend.Auth.Exception;

import com.sigap.backend.Exceptions.ConflictException;

// GlobalExceptionHandler la responde como 409
public class EmailAlreadyExistsException extends ConflictException {
    public EmailAlreadyExistsException() {
        super("El correo ya está registrado");
    }
}