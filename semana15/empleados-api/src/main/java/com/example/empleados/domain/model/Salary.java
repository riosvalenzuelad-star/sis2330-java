package com.example.empleados.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Salary(BigDecimal amount) {

    public Salary {
        if (amount == null) {
            throw new IllegalArgumentException("El salario es obligatorio");
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.signum() <= 0) {
            throw new IllegalArgumentException("El salario debe ser mayor a cero");
        }
        amount = scaled;
    }
}
