package com.example.employeemanagementapi.dto;
public record AuthResponse(String tokenType, String accessToken, String username, String role) {}
