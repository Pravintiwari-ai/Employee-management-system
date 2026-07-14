package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.EmployeeDTO;
import org.springframework.data.domain.Page;

public interface EmployeeService {

    EmployeeDTO createEmployee(EmployeeDTO employeeDTO);

    EmployeeDTO getEmployeeById(Long id);

    Page<EmployeeDTO> getAllEmployees(int page, int size, String sortBy, String sortDirection);

    Page<EmployeeDTO> getEmployeesByDepartment(String department, int page, int size, String sortBy, String sortDirection);

    Page<EmployeeDTO> searchEmployeesByName(String name, int page, int size, String sortBy, String sortDirection);

    EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO);

    void deleteEmployee(Long id);
}
