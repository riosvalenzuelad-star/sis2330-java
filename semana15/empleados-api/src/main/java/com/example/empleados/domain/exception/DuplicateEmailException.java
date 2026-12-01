package com.example.empleados.domain.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Ya existe un empleado con el email " + email);
    }
}
