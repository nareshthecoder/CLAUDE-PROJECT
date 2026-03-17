package com.example.demo.service;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.dto.EmployeeRequestDTO;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.exception.EmployeeNotFoundException;
import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class EmployeeService {

    private static final Set<String> VALID_DEPARTMENTS = Set.of(
            "Engineering", "Marketing", "Sales", "HR", "Finance", "Operations"
    );

    private static final Set<String> VALID_ROLES = Set.of(
            "Developer", "Senior Developer", "Tech Lead", "Manager",
            "Director", "VP", "Analyst", "Designer", "QA Engineer"
    );

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAllByDeletedAtIsNull().stream()
                .map(this::toDTO)
                .toList();
    }

    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return toDTO(employee);
    }

    public EmployeeDTO createEmployee(EmployeeRequestDTO request) {
        validateBusinessRules(request);
        if (employeeRepository.existsByEmailAndDeletedAtIsNull(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        Employee employee = new Employee(
                request.getName(),
                request.getEmail(),
                request.getDepartment(),
                request.getRole()
        );
        Employee saved = employeeRepository.save(employee);
        return toDTO(saved);
    }

    public EmployeeDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        Employee employee = employeeRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        validateBusinessRules(request);
        if (employeeRepository.existsByEmailAndIdNotAndDeletedAtIsNull(request.getEmail(), id)) {
            throw new DuplicateEmailException(request.getEmail());
        }

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setRole(request.getRole());

        Employee updated = employeeRepository.save(employee);
        return toDTO(updated);
    }

    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        employee.setDeletedAt(LocalDateTime.now());
        employeeRepository.save(employee);
    }

    private void validateBusinessRules(EmployeeRequestDTO request) {
        if (!VALID_DEPARTMENTS.contains(request.getDepartment())) {
            throw new BusinessRuleException(
                    "Invalid department '" + request.getDepartment() + "'. Valid departments: " + VALID_DEPARTMENTS
            );
        }
        if (!VALID_ROLES.contains(request.getRole())) {
            throw new BusinessRuleException(
                    "Invalid role '" + request.getRole() + "'. Valid roles: " + VALID_ROLES
            );
        }
    }

    private EmployeeDTO toDTO(Employee employee) {
        return new EmployeeDTO(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getRole()
        );
    }
}
