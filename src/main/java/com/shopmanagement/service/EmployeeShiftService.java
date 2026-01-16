package com.shopmanagement.service;

import com.shopmanagement.dto.EmployeeShiftDTO;
import com.shopmanagement.entity.Employee;
import com.shopmanagement.entity.EmployeeShift;
import com.shopmanagement.entity.EmployeeShift.ShiftStatus;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.EmployeeRepository;
import com.shopmanagement.repository.EmployeeShiftRepository;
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
public class EmployeeShiftService {

    private final EmployeeShiftRepository shiftRepository;
    private final EmployeeRepository employeeRepository;

    public List<EmployeeShiftDTO> getAllShifts() {
        return shiftRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public EmployeeShiftDTO getShiftById(Long id) {
        EmployeeShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));
        return convertToDTO(shift);
    }

    public EmployeeShiftDTO createShift(EmployeeShiftDTO dto) {
        log.info("Creating new shift for employee id: {}", dto.getEmployeeId());
        
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));
        
        EmployeeShift shift = new EmployeeShift();
        shift.setEmployee(employee);
        shift.setShiftDate(dto.getShiftDate());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setShiftType(dto.getShiftType());
        shift.setStatus(ShiftStatus.SCHEDULED);
        shift.setNotes(dto.getNotes());
        shift.setBreakDurationMinutes(dto.getBreakDurationMinutes());
        
        EmployeeShift savedShift = shiftRepository.save(shift);
        log.info("Created shift with id: {}", savedShift.getId());
        
        return convertToDTO(savedShift);
    }

    public EmployeeShiftDTO updateShift(Long id, EmployeeShiftDTO dto) {
        log.info("Updating shift with id: {}", id);
        
        EmployeeShift existingShift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));
        
        existingShift.setShiftDate(dto.getShiftDate());
        existingShift.setStartTime(dto.getStartTime());
        existingShift.setEndTime(dto.getEndTime());
        existingShift.setShiftType(dto.getShiftType());
        existingShift.setNotes(dto.getNotes());
        existingShift.setBreakDurationMinutes(dto.getBreakDurationMinutes());
        
        if (dto.getStatus() != null) {
            existingShift.setStatus(dto.getStatus());
        }
        
        EmployeeShift savedShift = shiftRepository.save(existingShift);
        log.info("Updated shift with id: {}", savedShift.getId());
        
        return convertToDTO(savedShift);
    }

    public EmployeeShiftDTO startShift(Long id) {
        log.info("Starting shift with id: {}", id);
        
        EmployeeShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));
        
        shift.setStatus(ShiftStatus.IN_PROGRESS);
        shift.setStartTime(LocalDateTime.now());
        
        EmployeeShift savedShift = shiftRepository.save(shift);
        return convertToDTO(savedShift);
    }

    public EmployeeShiftDTO endShift(Long id) {
        log.info("Ending shift with id: {}", id);
        
        EmployeeShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));
        
        shift.setStatus(ShiftStatus.COMPLETED);
        shift.setEndTime(LocalDateTime.now());
        
        EmployeeShift savedShift = shiftRepository.save(shift);
        return convertToDTO(savedShift);
    }

    public void deleteShift(Long id) {
        log.info("Deleting shift with id: {}", id);
        
        EmployeeShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));
        
        shiftRepository.delete(shift);
        log.info("Deleted shift with id: {}", id);
    }

    public List<EmployeeShiftDTO> getShiftsByEmployee(Long employeeId) {
        return shiftRepository.findByEmployeeId(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeShiftDTO> getShiftsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return shiftRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeShiftDTO> getActiveShifts() {
        return shiftRepository.findActiveShifts().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeShiftDTO> getShiftsByStatus(ShiftStatus status) {
        return shiftRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private EmployeeShiftDTO convertToDTO(EmployeeShift shift) {
        return EmployeeShiftDTO.builder()
                .id(shift.getId())
                .employeeId(shift.getEmployee().getId())
                .employeeName(shift.getEmployee().getFullName())
                .shiftDate(shift.getShiftDate())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .shiftType(shift.getShiftType())
                .status(shift.getStatus())
                .notes(shift.getNotes())
                .breakDurationMinutes(shift.getBreakDurationMinutes())
                .build();
    }
}
