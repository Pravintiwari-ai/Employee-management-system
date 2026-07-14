package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.EmployeeDTO;
import com.company.employeemanagement.exception.DuplicateResourceException;
import com.company.employeemanagement.exception.ResourceNotFoundException;
import com.company.employeemanagement.model.Employee;
import com.company.employeemanagement.repository.EmployeeRepository;
import com.company.employeemanagement.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2022, 3, 15))
                .build();

        employeeDTO = EmployeeDTO.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2022, 3, 15))
                .build();
    }

    @Test
    void createEmployee_shouldSaveAndReturnDTO_whenEmailIsUnique() {
        when(employeeRepository.existsByEmail(employeeDTO.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeDTO result = employeeService.createEmployee(employeeDTO);

        assertNotNull(result);
        assertEquals("Jane Doe", result.getName());
        assertEquals("jane.doe@example.com", result.getEmail());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_shouldThrowException_whenEmailAlreadyExists() {
        when(employeeRepository.existsByEmail(employeeDTO.getEmail())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(employeeDTO));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_shouldReturnDTO_whenEmployeeExists() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeDTO result = employeeService.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals(employee.getEmail(), result.getEmail());
    }

    @Test
    void getEmployeeById_shouldThrowException_whenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void getAllEmployees_shouldReturnPagedResults() {
        List<Employee> employees = Collections.singletonList(employee);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> employeePage = new PageImpl<>(employees, pageable, employees.size());

        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(employeePage);

        Page<EmployeeDTO> result = employeeService.getAllEmployees(0, 10, "id", "asc");

        assertEquals(1, result.getTotalElements());
        assertEquals("Jane Doe", result.getContent().get(0).getName());
    }

    @Test
    void updateEmployee_shouldUpdateFields_whenEmployeeExists() {
        EmployeeDTO updateDTO = EmployeeDTO.builder()
                .name("Jane Smith")
                .email("jane.doe@example.com")
                .department("Engineering")
                .position("Senior Software Engineer")
                .salary(110000.0)
                .dateOfJoining(LocalDate.of(2022, 3, 15))
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeDTO result = employeeService.updateEmployee(1L, updateDTO);

        assertEquals("Jane Smith", result.getName());
        assertEquals("Senior Software Engineer", result.getPosition());
        assertEquals(110000.0, result.getSalary());
    }

    @Test
    void updateEmployee_shouldThrowException_whenEmployeeNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.updateEmployee(99L, employeeDTO));
    }

    @Test
    void deleteEmployee_shouldRemoveEmployee_whenEmployeeExists() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        doNothing().when(employeeRepository).delete(employee);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).delete(employee);
    }

    @Test
    void deleteEmployee_shouldThrowException_whenEmployeeNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.deleteEmployee(99L));
        verify(employeeRepository, never()).delete(any(Employee.class));
    }
}
