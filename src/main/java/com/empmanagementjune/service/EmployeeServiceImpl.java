package com.empmanagementjune.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.empmanagementjune.entity.Employee;
import com.empmanagementjune.repository.EmployeeRepository;

import java.util.List;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public Employee add(Employee employee) {
        employee.setId(null); // client cannot overwrite an existing record
        if (repository.existsByEmail(employee.getEmail())) throw conflict("Email already exists");
        if (repository.existsByMobile(employee.getMobile())) throw conflict("Mobile already exists");
        return repository.save(employee);
    }

    @Override
    public Employee update(Long id, Employee data) {
        Employee existing = getById(id);
        if (repository.existsByEmailAndIdNot(data.getEmail(), id)) throw conflict("Email already exists");
        if (repository.existsByMobileAndIdNot(data.getMobile(), id)) throw conflict("Mobile already exists");
        existing.setName(data.getName());
        existing.setSalary(data.getSalary());
        existing.setDateOfBirth(data.getDateOfBirth());
        existing.setEmail(data.getEmail());
        existing.setMobile(data.getMobile());
        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        repository.delete(getById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> search(String keyword) {
        String k = keyword.trim();
        return repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrMobileContaining(k, k, k);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
