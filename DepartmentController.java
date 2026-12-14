package com.example.employeemanagementapi.controller;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.example.employeemanagementapi.entity.Department;
import com.example.employeemanagementapi.repository.DepartmentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/departments")
public class DepartmentController {
 private final DepartmentRepository departments;
 public DepartmentController(DepartmentRepository departments){this.departments=departments;}
 public record DepartmentRequest(@NotBlank String name){}
 @GetMapping public List<Department> all(){return departments.findAll();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Department create(@Valid @RequestBody DepartmentRequest req){return departments.save(new Department(req.name()));}
 @GetMapping("/{id}") public Department get(@PathVariable Long id){return departments.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Department not found"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){departments.delete(get(id));}
}
