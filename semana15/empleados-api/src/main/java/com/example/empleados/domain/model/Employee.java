package com.example.empleados.domain.model;

public class Employee {

    private final Long id;
    private String name;
    private String email;
    private String department;
    private Salary salary;

    public Employee(Long id, String name, String email, String department, Salary salary) {
        validate(name, email, salary);
        this.id = id;
        this.name = name.trim();
        this.email = email.trim();
        this.department = department;
        this.salary = salary;
    }

    public static Employee create(String name, String email, String department, Salary salary) {
        return new Employee(null, name, email, department, salary);
    }

    public Employee withId(Long newId) {
        return new Employee(newId, name, email, department, salary);
    }

    public void update(String newName, String newEmail, String newDepartment, Salary newSalary) {
        validate(newName, newEmail, newSalary);
        this.name = newName.trim();
        this.email = newEmail.trim();
        this.department = newDepartment;
        this.salary = newSalary;
    }

    private static void validate(String name, String email, Salary salary) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("El email no es valido");
        }
        if (salary == null) {
            throw new IllegalArgumentException("El salario es obligatorio");
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public Salary getSalary() {
        return salary;
    }
}
