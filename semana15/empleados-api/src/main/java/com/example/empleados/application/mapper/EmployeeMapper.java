package com.example.empleados.application.mapper;

import com.example.empleados.application.dto.EmployeeRequest;
import com.example.empleados.application.dto.EmployeeResponse;
import com.example.empleados.domain.model.Employee;
import com.example.empleados.domain.model.Salary;

public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static Employee toDomain(EmployeeRequest request) {
        return Employee.create(
                request.name(),
                request.email(),
                request.department(),
                new Salary(request.salary()));
    }

    public static EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary().amount());
    }
}
