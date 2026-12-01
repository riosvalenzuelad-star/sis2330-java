package com.example.empleados.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SalaryTest {

    @Test
    void createsWithPositiveAmount() {
        Salary salary = new Salary(new BigDecimal("4500.50"));
        assertEquals(new BigDecimal("4500.50"), salary.amount());
    }

    @Test
    void normalizesToTwoDecimals() {
        assertEquals(new Salary(new BigDecimal("1000")), new Salary(new BigDecimal("1000.00")));
    }

    @Test
    void rejectsZero() {
        assertThrows(IllegalArgumentException.class, () -> new Salary(BigDecimal.ZERO));
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> new Salary(new BigDecimal("-10")));
    }

    @Test
    void rejectsNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> new Salary(null));
    }

    @Test
    void rejectsAmountThatRoundsToZero() {
        assertThrows(IllegalArgumentException.class, () -> new Salary(new BigDecimal("0.001")));
    }
}
