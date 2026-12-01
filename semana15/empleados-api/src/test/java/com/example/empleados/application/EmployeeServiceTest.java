package com.example.empleados.application;

import com.example.empleados.application.dto.EmployeeRequest;
import com.example.empleados.application.dto.EmployeeResponse;
import com.example.empleados.domain.exception.DuplicateEmailException;
import com.example.empleados.domain.exception.EmployeeNotFoundException;
import com.example.empleados.domain.model.Employee;
import com.example.empleados.domain.model.Salary;
import com.example.empleados.domain.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    private EmployeeRequest request(String name, String email, String salary) {
        return new EmployeeRequest(name, email, "Ventas", new BigDecimal(salary));
    }

    private Employee existing(Long id, String name, String email) {
        return Employee.create(name, email, "Ventas", new Salary(new BigDecimal("4500"))).withId(id);
    }

    @Test
    void createSavesAndReturnsTheResponseWithId() {
        when(repository.existsByEmail("ana@empresa.com")).thenReturn(false);
        when(repository.save(any(Employee.class)))
                .thenAnswer(invocation -> ((Employee) invocation.getArgument(0)).withId(1L));

        EmployeeResponse response = service.create(request("Ana Lopez", "ana@empresa.com", "4500.00"));

        assertEquals(1L, response.id());
        assertEquals("Ana Lopez", response.name());
        assertEquals(new BigDecimal("4500.00"), response.salary());
        verify(repository).save(any(Employee.class));
    }

    @Test
    void createRejectsDuplicateEmailWithoutSaving() {
        when(repository.existsByEmail("ana@empresa.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.create(request("Ana Lopez", "ana@empresa.com", "4500")));
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void createRejectsInvalidSalaryWithoutTouchingTheRepository() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(request("Ana Lopez", "ana@empresa.com", "-5")));
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void findByIdReturnsTheEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing(1L, "Ana", "ana@empresa.com")));

        EmployeeResponse response = service.findById(1L);

        assertEquals("Ana", response.name());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void findAllMapsEveryEmployee() {
        when(repository.findAll()).thenReturn(List.of(
                existing(1L, "Ana", "ana@empresa.com"),
                existing(2L, "Luis", "luis@empresa.com")));

        List<EmployeeResponse> responses = service.findAll();

        assertEquals(2, responses.size());
        assertEquals("Luis", responses.get(1).name());
    }

    @Test
    void updateChangesTheDataAndSaves() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing(1L, "Ana", "ana@empresa.com")));
        when(repository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = service.update(1L, request("Ana Maria", "ana@empresa.com", "5000"));

        assertEquals("Ana Maria", response.name());
        assertEquals(new BigDecimal("5000.00"), response.salary());
    }

    @Test
    void updateRejectsAnEmailUsedByAnotherEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing(1L, "Ana", "ana@empresa.com")));
        when(repository.existsByEmail("otro@empresa.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.update(1L, request("Ana", "otro@empresa.com", "4500")));
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void updateThrowsWhenTheEmployeeDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> service.update(99L, request("Ana", "ana@empresa.com", "4500")));
    }

    @Test
    void deleteRemovesAnExistingEmployee() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenMissingAndDoesNotDelete() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(EmployeeNotFoundException.class, () -> service.delete(99L));
        verify(repository, never()).deleteById(anyLong());
    }
}
