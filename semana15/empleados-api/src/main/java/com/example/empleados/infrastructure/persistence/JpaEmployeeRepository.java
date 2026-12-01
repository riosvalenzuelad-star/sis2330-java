package com.example.empleados.infrastructure.persistence;

import com.example.empleados.domain.model.Employee;
import com.example.empleados.domain.model.Salary;
import com.example.empleados.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaEmployeeRepository implements EmployeeRepository {

    private final SpringDataEmployeeRepository jpa;

    public JpaEmployeeRepository(SpringDataEmployeeRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Employee save(Employee employee) {
        return toDomain(jpa.save(toEntity(employee)));
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Employee> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }

    private EmployeeJpaEntity toEntity(Employee employee) {
        return new EmployeeJpaEntity(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary().amount());
    }

    private Employee toDomain(EmployeeJpaEntity entity) {
        return new Employee(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getDepartment(),
                new Salary(entity.getSalary()));
    }
}
