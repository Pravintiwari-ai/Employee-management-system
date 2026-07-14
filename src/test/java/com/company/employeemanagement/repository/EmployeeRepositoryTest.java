package com.company.employeemanagement.repository;

import com.company.employeemanagement.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();

        employeeRepository.save(Employee.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .department("Engineering")
                .position("Backend Developer")
                .salary(90000.0)
                .dateOfJoining(LocalDate.of(2021, 6, 1))
                .build());

        employeeRepository.save(Employee.builder()
                .name("Bob Williams")
                .email("bob@example.com")
                .department("Sales")
                .position("Sales Executive")
                .salary(70000.0)
                .dateOfJoining(LocalDate.of(2020, 1, 15))
                .build());

        employeeRepository.save(Employee.builder()
                .name("Alice Chen")
                .email("alice.chen@example.com")
                .department("Engineering")
                .position("Frontend Developer")
                .salary(85000.0)
                .dateOfJoining(LocalDate.of(2023, 2, 10))
                .build());
    }

    @Test
    void findByEmail_shouldReturnEmployee_whenEmailExists() {
        Optional<Employee> found = employeeRepository.findByEmail("alice@example.com");

        assertTrue(found.isPresent());
        assertEquals("Alice Johnson", found.get().getName());
    }

    @Test
    void existsByEmail_shouldReturnTrue_whenEmailExists() {
        assertTrue(employeeRepository.existsByEmail("bob@example.com"));
        assertFalse(employeeRepository.existsByEmail("nobody@example.com"));
    }

    @Test
    void findByDepartmentIgnoreCase_shouldReturnMatchingEmployees() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Employee> result = employeeRepository.findByDepartmentIgnoreCase("engineering", pageable);

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void findByNameContainingIgnoreCase_shouldReturnMatchingEmployees() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Employee> result = employeeRepository.findByNameContainingIgnoreCase("alice", pageable);

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void findAll_withPagination_shouldReturnCorrectPageSize() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("name"));
        Page<Employee> result = employeeRepository.findAll(pageable);

        assertEquals(2, result.getContent().size());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }
}
