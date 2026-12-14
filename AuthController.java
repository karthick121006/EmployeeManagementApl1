package com.example.employeemanagementapi.controller;
import com.example.employeemanagementapi.dto.*;
import com.example.employeemanagementapi.entity.AppUser;
import com.example.employeemanagementapi.entity.Role;
import com.example.employeemanagementapi.repository.UserRepository;
import com.example.employeemanagementapi.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager authManager; private final JwtService jwtService;
 public AuthController(UserRepository users,PasswordEncoder encoder,AuthenticationManager authManager,JwtService jwtService){this.users=users;this.encoder=encoder;this.authManager=authManager;this.jwtService=jwtService;}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request){
  if(users.existsByUsername(request.username()))return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Username already exists"));
  AppUser user=users.save(new AppUser(request.username(),encoder.encode(request.password()),Role.USER));
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","User registered successfully","username",user.getUsername(),"role",user.getRole().name()));
 }
 @PostMapping("/login") public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
  authManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(),request.password()));
  AppUser user=users.findByUsername(request.username()).orElseThrow();
  return ResponseEntity.ok(new AuthResponse("Bearer",jwtService.generateToken(user),user.getUsername(),user.getRole().name()));
 }
}
