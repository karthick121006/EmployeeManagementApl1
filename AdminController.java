package com.example.employeemanagementapi.controller;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
@RestController @SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/admin")
public class AdminController {
 @GetMapping("/dashboard") public Map<String,String> dashboard(){return Map.of("message","Welcome, ADMIN. You can access this protected endpoint.");}
}
