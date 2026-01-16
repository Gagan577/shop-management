package com.shopmanagement.controller;

import com.shopmanagement.dto.EmployeeShiftDTO;
import com.shopmanagement.entity.EmployeeShift.ShiftStatus;
import com.shopmanagement.service.EmployeeShiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/shifts")
@RequiredArgsConstructor
@Tag(name = "Employee Shift Logging", description = "Employee shift logging and management APIs")
public class EmployeeShiftController {

    private final EmployeeShiftService shiftService;

    @GetMapping
    @Operation(summary = "Get all shifts", description = "Retrieve a list of all shifts")
    public ResponseEntity<List<EmployeeShiftDTO>> getAllShifts() {
        return ResponseEntity.ok(shiftService.getAllShifts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get shift by ID", description = "Retrieve a shift by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shift found"),
            @ApiResponse(responseCode = "404", description = "Shift not found")
    })
    public ResponseEntity<EmployeeShiftDTO> getShiftById(
            @Parameter(description = "Shift ID") @PathVariable Long id) {
        return ResponseEntity.ok(shiftService.getShiftById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new shift", description = "Schedule a new employee shift")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Shift created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<EmployeeShiftDTO> createShift(@Valid @RequestBody EmployeeShiftDTO shiftDTO) {
        EmployeeShiftDTO createdShift = shiftService.createShift(shiftDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdShift);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a shift", description = "Update an existing shift")
    public ResponseEntity<EmployeeShiftDTO> updateShift(
            @Parameter(description = "Shift ID") @PathVariable Long id,
            @Valid @RequestBody EmployeeShiftDTO shiftDTO) {
        return ResponseEntity.ok(shiftService.updateShift(id, shiftDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a shift", description = "Delete a shift")
    public ResponseEntity<Void> deleteShift(
            @Parameter(description = "Shift ID") @PathVariable Long id) {
        shiftService.deleteShift(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Start a shift", description = "Mark a shift as started")
    public ResponseEntity<EmployeeShiftDTO> startShift(
            @Parameter(description = "Shift ID") @PathVariable Long id) {
        return ResponseEntity.ok(shiftService.startShift(id));
    }

    @PostMapping("/{id}/end")
    @Operation(summary = "End a shift", description = "Mark a shift as ended")
    public ResponseEntity<EmployeeShiftDTO> endShift(
            @Parameter(description = "Shift ID") @PathVariable Long id) {
        return ResponseEntity.ok(shiftService.endShift(id));
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get shifts by employee", description = "Retrieve shifts for a specific employee")
    public ResponseEntity<List<EmployeeShiftDTO>> getShiftsByEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long employeeId) {
        return ResponseEntity.ok(shiftService.getShiftsByEmployee(employeeId));
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get shifts by date range", description = "Retrieve shifts within a date range")
    public ResponseEntity<List<EmployeeShiftDTO>> getShiftsByDateRange(
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(shiftService.getShiftsByDateRange(startDate, endDate));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active shifts", description = "Retrieve currently active shifts")
    public ResponseEntity<List<EmployeeShiftDTO>> getActiveShifts() {
        return ResponseEntity.ok(shiftService.getActiveShifts());
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get shifts by status", description = "Retrieve shifts by status")
    public ResponseEntity<List<EmployeeShiftDTO>> getShiftsByStatus(
            @Parameter(description = "Shift status") @PathVariable ShiftStatus status) {
        return ResponseEntity.ok(shiftService.getShiftsByStatus(status));
    }
}
