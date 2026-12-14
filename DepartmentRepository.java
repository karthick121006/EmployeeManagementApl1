package com.example.employeemanagementapi.repository;
import com.example.employeemanagementapi.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department,Long> {}
