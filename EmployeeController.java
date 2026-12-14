package com.example.employeemanagementapi.controller;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.example.employeemanagementapi.dto.EmployeeRequest;
import com.example.employeemanagementapi.dto.EmployeeResponse;
import com.example.employeemanagementapi.entity.Department;
import com.example.employeemanagementapi.entity.Employee;
import com.example.employeemanagementapi.repository.DepartmentRepository;
import com.example.employeemanagementapi.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/employees")
public class EmployeeController {
 private final EmployeeRepository employees; private final DepartmentRepository departments;
 public EmployeeController(EmployeeRepository employees,DepartmentRepository departments){this.employees=employees;this.departments=departments;}
 @GetMapping public List<EmployeeResponse> all(){return employees.findAll().stream().map(EmployeeResponse::from).toList();}
 @GetMapping("/{id}") public EmployeeResponse get(@PathVariable Long id){return EmployeeResponse.from(find(id));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public EmployeeResponse create(@Valid @RequestBody EmployeeRequest req){return EmployeeResponse.from(employees.save(new Employee(req.name(),req.email(),req.designation(),department(req.departmentId()))));}
 @PutMapping("/{id}") public EmployeeResponse update(@PathVariable Long id,@Valid @RequestBody EmployeeRequest req){Employee e=find(id);e.setName(req.name());e.setEmail(req.email());e.setDesignation(req.designation());e.setDepartment(department(req.departmentId()));return EmployeeResponse.from(employees.save(e));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){employees.delete(find(id));}
 private Employee find(Long id){return employees.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee not found"));}
 private Department department(Long id){if(id==null)return null;return departments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Department not found"));}
}
