package com.example.empleados.application;

import com.example.empleados.application.dto.EmployeeRequest;
import com.example.empleados.application.dto.EmployeeResponse;
import com.example.empleados.application.mapper.EmployeeMapper;
import com.example.empleados.domain.exception.DuplicateEmailException;
import com.example.empleados.domain.exception.EmployeeNotFoundException;
import com.example.empleados.domain.model.Employee;
import com.example.empleados.domain.model.Salary;
import com.example.empleados.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        Employee employee = EmployeeMapper.toDomain(request);
        if (repository.existsByEmail(employee.getEmail())) {
            throw new DuplicateEmailException(employee.getEmail());
        }
        return EmployeeMapper.toResponse(repository.save(employee));
    }

    public List<EmployeeResponse> findAll() {
        return repository.findAll().stream().map(EmployeeMapper::toResponse).toList();
    }

    public EmployeeResponse findById(Long id) {
        return EmployeeMapper.toResponse(find(id));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee existing = find(id);
        String previousEmail = existing.getEmail();
        existing.update(
                request.name(),
                request.email(),
                request.department(),
                new Salary(request.salary()));
        if (!existing.getEmail().equals(previousEmail) && repository.existsByEmail(existing.getEmail())) {
            throw new DuplicateEmailException(existing.getEmail());
        }
        return EmployeeMapper.toResponse(repository.save(existing));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private Employee find(Long id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
