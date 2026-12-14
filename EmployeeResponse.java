package com.example.employeemanagementapi.dto;
import com.example.employeemanagementapi.entity.Employee;
public record EmployeeResponse(Long id,String name,String email,String designation,Long departmentId,String departmentName) {
 public static EmployeeResponse from(Employee e){return new EmployeeResponse(e.getId(),e.getName(),e.getEmail(),e.getDesignation(),e.getDepartment()==null?null:e.getDepartment().getId(),e.getDepartment()==null?null:e.getDepartment().getName());}
}
