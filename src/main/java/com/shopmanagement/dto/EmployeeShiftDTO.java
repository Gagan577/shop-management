package com.shopmanagement.dto;

import com.shopmanagement.entity.EmployeeShift.ShiftStatus;
import com.shopmanagement.entity.EmployeeShift.ShiftType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeShiftDTO {
    
    private Long id;
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    private String employeeName;
    
    @NotNull(message = "Shift date is required")
    private LocalDateTime shiftDate;
    
    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    @NotNull(message = "Shift type is required")
    private ShiftType shiftType;
    
    private ShiftStatus status;
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
    
    @Min(value = 0, message = "Break duration cannot be negative")
    private Integer breakDurationMinutes;
}
