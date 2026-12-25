package com.empmanagementjune.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.empmanagementjune.entity.Employee;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<com.empmanagementjune.entity.Employee, Long> {

    boolean existsByEmail(String email);
    boolean existsByMobile(String mobile);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByMobileAndIdNot(String mobile, Long id);

    List<Employee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrMobileContaining(
            String name, String email, String mobile);

    @Query("select e from Employee e where month(e.dateOfBirth) = :month and day(e.dateOfBirth) = :day")
    List<Employee> findByBirthday(@Param("month") int month, @Param("day") int day);
}
