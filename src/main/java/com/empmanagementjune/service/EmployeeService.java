package com.empmanagementjune.service;

import java.util.List;

import com.empmanagementjune.entity.Employee;

public interface EmployeeService {
    com.empmanagementjune.entity.Employee add(com.empmanagementjune.entity.Employee employee);
    com.empmanagementjune.entity.Employee update(Long id, com.empmanagementjune.entity.Employee employee);
    void delete(Long id);
    com.empmanagementjune.entity.Employee getById(Long id);
    List<com.empmanagementjune.entity.Employee> getAll();
    List<Employee> search(String keyword);
}
