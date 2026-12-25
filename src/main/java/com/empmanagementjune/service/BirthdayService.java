package com.empmanagementjune.service;

import java.util.List;

import com.empmanagementjune.entity.Employee;

public interface BirthdayService {
    List<Employee> todaysBirthdays();
    int wishAll();
    void wish(Long employeeId);
}
