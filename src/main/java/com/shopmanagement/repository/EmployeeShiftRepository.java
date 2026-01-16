package com.shopmanagement.repository;

import com.shopmanagement.entity.EmployeeShift;
import com.shopmanagement.entity.EmployeeShift.ShiftStatus;
import com.shopmanagement.entity.EmployeeShift.ShiftType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmployeeShiftRepository extends JpaRepository<EmployeeShift, Long> {
    
    List<EmployeeShift> findByEmployeeId(Long employeeId);
    
    List<EmployeeShift> findByStatus(ShiftStatus status);
    
    List<EmployeeShift> findByShiftType(ShiftType shiftType);
    
    @Query("SELECT s FROM EmployeeShift s WHERE s.shiftDate BETWEEN :startDate AND :endDate")
    List<EmployeeShift> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT s FROM EmployeeShift s WHERE s.employee.id = :employeeId AND s.shiftDate BETWEEN :startDate AND :endDate")
    List<EmployeeShift> findByEmployeeAndDateRange(@Param("employeeId") Long employeeId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT s FROM EmployeeShift s WHERE s.status = 'IN_PROGRESS'")
    List<EmployeeShift> findActiveShifts();
}
