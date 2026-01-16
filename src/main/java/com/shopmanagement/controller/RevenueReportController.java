package com.shopmanagement.controller;

import com.shopmanagement.dto.RevenueReportDTO;
import com.shopmanagement.service.RevenueReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/reports/revenue")
@RequiredArgsConstructor
@Tag(name = "Daily Revenue Reporting", description = "Revenue reporting and analytics APIs")
public class RevenueReportController {

    private final RevenueReportService revenueReportService;

    @GetMapping("/daily")
    @Operation(summary = "Get daily revenue report", description = "Generate a revenue report for a specific day")
    public ResponseEntity<RevenueReportDTO> getDailyReport(
            @Parameter(description = "Report date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(revenueReportService.getDailyReport(date));
    }

    @GetMapping("/daily/today")
    @Operation(summary = "Get today's revenue report", description = "Generate today's revenue report")
    public ResponseEntity<RevenueReportDTO> getTodayReport() {
        return ResponseEntity.ok(revenueReportService.getDailyReport(LocalDate.now()));
    }

    @GetMapping("/weekly")
    @Operation(summary = "Get weekly revenue report", description = "Generate a revenue report for a week")
    public ResponseEntity<RevenueReportDTO> getWeeklyReport(
            @Parameter(description = "Week start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        return ResponseEntity.ok(revenueReportService.getWeeklyReport(startDate));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Get monthly revenue report", description = "Generate a revenue report for a month")
    public ResponseEntity<RevenueReportDTO> getMonthlyReport(
            @Parameter(description = "Year") @RequestParam int year,
            @Parameter(description = "Month (1-12)") @RequestParam int month) {
        return ResponseEntity.ok(revenueReportService.getMonthlyReport(year, month));
    }

    @GetMapping("/custom")
    @Operation(summary = "Get custom range report", description = "Generate a revenue report for a custom date range")
    public ResponseEntity<RevenueReportDTO> getCustomRangeReport(
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(revenueReportService.getCustomRangeReport(startDate, endDate));
    }
}
