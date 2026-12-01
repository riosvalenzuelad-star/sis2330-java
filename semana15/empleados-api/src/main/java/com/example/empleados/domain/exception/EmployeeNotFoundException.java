package com.example.empleados.domain.exception;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(Long id) {
        super("No existe un empleado con id " + id);
    }
}
