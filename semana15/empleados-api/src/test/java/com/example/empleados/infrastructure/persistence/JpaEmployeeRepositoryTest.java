package com.example.empleados.infrastructure.persistence;

import com.example.empleados.domain.model.Employee;
import com.example.empleados.domain.model.Salary;
import com.example.empleados.domain.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import(JpaEmployeeRepository.class)
class JpaEmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    private Employee newEmployee(String name, String email) {
        return Employee.create(name, email, "Ventas", new Salary(new BigDecimal("4500")));
    }

    @Test
    void saveAssignsAnId() {
        Employee saved = repository.save(newEmployee("Ana", "ana@empresa.com"));

        assertNotNull(saved.getId());
    }

    @Test
    void findByIdReturnsTheStoredData() {
        Employee saved = repository.save(newEmployee("Ana", "ana@empresa.com"));

        Optional<Employee> found = repository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Ana", found.get().getName());
        assertEquals(new Salary(new BigDecimal("4500")), found.get().getSalary());
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(repository.findById(9999L).isEmpty());
    }

    @Test
    void findAllReturnsEveryEmployee() {
        repository.save(newEmployee("Ana", "ana@empresa.com"));
        repository.save(newEmployee("Luis", "luis@empresa.com"));

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void saveUpdatesAnExistingEmployee() {
        Employee saved = repository.save(newEmployee("Ana", "ana@empresa.com"));
        saved.update("Ana Maria", "ana@empresa.com", "Finanzas", new Salary(new BigDecimal("6000")));

        repository.save(saved);

        Employee found = repository.findById(saved.getId()).orElseThrow();
        assertEquals("Ana Maria", found.getName());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void deleteByIdRemovesTheEmployee() {
        Employee saved = repository.save(newEmployee("Ana", "ana@empresa.com"));

        repository.deleteById(saved.getId());

        assertFalse(repository.existsById(saved.getId()));
    }

    @Test
    void existsByEmailDetectsAStoredEmail() {
        repository.save(newEmployee("Ana", "ana@empresa.com"));

        assertTrue(repository.existsByEmail("ana@empresa.com"));
        assertFalse(repository.existsByEmail("nadie@empresa.com"));
    }
}
