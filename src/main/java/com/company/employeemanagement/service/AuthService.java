package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.JwtResponse;
import com.company.employeemanagement.dto.LoginRequest;
import com.company.employeemanagement.dto.RegisterRequest;

public interface AuthService {

    JwtResponse login(LoginRequest loginRequest);

    void register(RegisterRequest registerRequest);
}
