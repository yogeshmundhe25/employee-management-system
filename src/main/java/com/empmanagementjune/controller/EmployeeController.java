package com.empmanagementjune.controller;



import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.empmanagementjune.entity.Employee;
import com.empmanagementjune.service.BirthdayService;
import com.empmanagementjune.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final BirthdayService birthdayService;

    public EmployeeController(EmployeeService employeeService, BirthdayService birthdayService) {
        this.employeeService = employeeService;
        this.birthdayService = birthdayService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee add(@Valid @RequestBody Employee employee) {
        return employeeService.add(employee);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable("id") Long id, @Valid @RequestBody Employee employee) {
        return employeeService.update(id, employee);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        employeeService.delete(id);
    }

    @GetMapping("/{id}")
    public Employee getById(@PathVariable("id") Long id) {
        return employeeService.getById(id);
    }

    @GetMapping
    public List<Employee> getAll() {
        return employeeService.getAll();
    }

    @GetMapping("/search")
    public List<Employee> search(@RequestParam("keyword") String keyword) {
        return employeeService.search(keyword);
    }

    @GetMapping("/birthdays/today")
    public List<Employee> todaysBirthdays() {
        return birthdayService.todaysBirthdays();
    }

    @PostMapping("/birthdays/wish")
    public Map<String, Integer> wishAll() {
        return Map.of("sent", birthdayService.wishAll());
    }

    @PostMapping("/{id}/wish")
    public Map<String, String> wish(@PathVariable("id") Long id) {
        birthdayService.wish(id);
        return Map.of("message", "Birthday wish sent");
    }
}
