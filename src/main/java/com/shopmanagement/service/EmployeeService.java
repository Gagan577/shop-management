package com.shopmanagement.service;

import com.shopmanagement.dto.EmployeeDTO;
import com.shopmanagement.entity.Employee;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeDTO> getActiveEmployees() {
        return employeeRepository.findByIsActiveTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return convertToDTO(employee);
    }

    public EmployeeDTO getEmployeeByEmployeeId(String employeeId) {
        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with employee ID: " + employeeId));
        return convertToDTO(employee);
    }

    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        log.info("Creating new employee with ID: {}", dto.getEmployeeId());
        
        if (employeeRepository.findByEmployeeId(dto.getEmployeeId()).isPresent()) {
            throw new IllegalArgumentException("Employee with ID " + dto.getEmployeeId() + " already exists");
        }
        
        if (employeeRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Employee with email " + dto.getEmail() + " already exists");
        }
        
        Employee employee = convertToEntity(dto);
        employee.setHireDate(dto.getHireDate() != null ? dto.getHireDate() : LocalDateTime.now());
        employee.setIsActive(true);
        
        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Created employee with id: {}", savedEmployee.getId());
        
        return convertToDTO(savedEmployee);
    }

    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        log.info("Updating employee with id: {}", id);
        
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        existingEmployee.setFirstName(dto.getFirstName());
        existingEmployee.setLastName(dto.getLastName());
        existingEmployee.setPhone(dto.getPhone());
        existingEmployee.setPosition(dto.getPosition());
        existingEmployee.setDepartment(dto.getDepartment());
        
        if (dto.getIsActive() != null) {
            existingEmployee.setIsActive(dto.getIsActive());
        }
        
        Employee savedEmployee = employeeRepository.save(existingEmployee);
        log.info("Updated employee with id: {}", savedEmployee.getId());
        
        return convertToDTO(savedEmployee);
    }

    public void deleteEmployee(Long id) {
        log.info("Deactivating employee with id: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        employee.setIsActive(false);
        employeeRepository.save(employee);
        log.info("Deactivated employee with id: {}", id);
    }

    public List<EmployeeDTO> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeDTO> getEmployeesByPosition(String position) {
        return employeeRepository.findByPosition(position).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeDTO> searchEmployees(String name) {
        return employeeRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        return EmployeeDTO.builder()
                .id(employee.getId())
                .employeeId(employee.getEmployeeId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .position(employee.getPosition())
                .department(employee.getDepartment())
                .hireDate(employee.getHireDate())
                .isActive(employee.getIsActive())
                .build();
    }

    private Employee convertToEntity(EmployeeDTO dto) {
        return Employee.builder()
                .employeeId(dto.getEmployeeId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .position(dto.getPosition())
                .department(dto.getDepartment())
                .build();
    }
}
