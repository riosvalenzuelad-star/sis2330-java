package com.example.empleados.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmployeeTest {

    private static final Salary SALARY = new Salary(new BigDecimal("3000"));

    @Test
    void createsValidEmployeeWithoutId() {
        Employee employee = Employee.create("Ana Lopez", "ana@empresa.com", "Ventas", SALARY);
        assertNull(employee.getId());
        assertEquals("Ana Lopez", employee.getName());
        assertEquals(SALARY, employee.getSalary());
    }

    @Test
    void trimsNameAndEmail() {
        Employee employee = Employee.create("  Ana  ", "  ana@empresa.com  ", "Ventas", SALARY);
        assertEquals("Ana", employee.getName());
        assertEquals("ana@empresa.com", employee.getEmail());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> Employee.create("   ", "ana@empresa.com", "Ventas", SALARY));
    }

    @Test
    void rejectsNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> Employee.create(null, "ana@empresa.com", "Ventas", SALARY));
    }

    @Test
    void rejectsEmailWithoutAtSign() {
        assertThrows(IllegalArgumentException.class,
                () -> Employee.create("Ana", "anaempresa.com", "Ventas", SALARY));
    }

    @Test
    void rejectsNullSalary() {
        assertThrows(IllegalArgumentException.class,
                () -> Employee.create("Ana", "ana@empresa.com", "Ventas", null));
    }

    @Test
    void withIdKeepsTheData() {
        Employee employee = Employee.create("Ana", "ana@empresa.com", "Ventas", SALARY).withId(5L);
        assertEquals(5L, employee.getId());
        assertEquals("Ana", employee.getName());
    }

    @Test
    void updateChangesTheData() {
        Employee employee = Employee.create("Ana", "ana@empresa.com", "Ventas", SALARY);
        employee.update("Ana Maria", "ana.maria@empresa.com", "Finanzas", new Salary(new BigDecimal("5000")));
        assertEquals("Ana Maria", employee.getName());
        assertEquals("Finanzas", employee.getDepartment());
        assertEquals(new Salary(new BigDecimal("5000")), employee.getSalary());
    }

    @Test
    void updateWithInvalidDataKeepsThePreviousState() {
        Employee employee = Employee.create("Ana", "ana@empresa.com", "Ventas", SALARY);
        assertThrows(IllegalArgumentException.class,
                () -> employee.update("", "otro@empresa.com", "Finanzas", SALARY));
        assertEquals("Ana", employee.getName());
        assertEquals("ana@empresa.com", employee.getEmail());
    }
}
