package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
}
