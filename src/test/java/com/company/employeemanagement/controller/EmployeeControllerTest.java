package com.company.employeemanagement.controller;

import com.company.employeemanagement.dto.EmployeeDTO;
import com.company.employeemanagement.model.Role;
import com.company.employeemanagement.model.User;
import com.company.employeemanagement.repository.EmployeeRepository;
import com.company.employeemanagement.repository.UserRepository;
import com.company.employeemanagement.security.JwtUtil;
import com.company.employeemanagement.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private String token;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        userRepository.deleteAll();

        User user = User.builder()
                .username("testuser")
                .email("testuser@example.com")
                .password(passwordEncoder.encode("password123"))
                .role(Role.ROLE_USER)
                .build();
        user = userRepository.save(user);

        token = jwtUtil.generateToken(UserPrincipal.build(user));
    }

    @Test
    void createEmployee_shouldReturn401_whenNoTokenProvided() throws Exception {
        EmployeeDTO dto = buildSampleEmployee();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createEmployee_shouldReturn201_whenAuthenticated() throws Exception {
        EmployeeDTO dto = buildSampleEmployee();

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"));
    }

    @Test
    void createEmployee_shouldReturn400_whenValidationFails() throws Exception {
        EmployeeDTO dto = buildSampleEmployee();
        dto.setEmail("not-a-valid-email");

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllEmployees_shouldReturnPagedList() throws Exception {
        mockMvc.perform(post("/api/employees")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildSampleEmployee())));

        mockMvc.perform(get("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "name")
                        .param("sortDirection", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void deleteEmployee_shouldReturn404_whenEmployeeDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/employees/999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    private EmployeeDTO buildSampleEmployee() {
        return EmployeeDTO.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2022, 3, 15))
                .build();
    }
}
