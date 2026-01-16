package com.shopmanagement.graphql;

import com.shopmanagement.dto.SupplierDTO;
import com.shopmanagement.dto.CustomerDTO;
import com.shopmanagement.dto.SalesTransactionDTO;
import com.shopmanagement.dto.FeedbackDTO;
import com.shopmanagement.dto.RevenueReportDTO;
import com.shopmanagement.entity.Customer.LoyaltyTier;
import com.shopmanagement.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class GeneralGraphQLController {

    private final SupplierService supplierService;
    private final CustomerService customerService;
    private final SalesTransactionService transactionService;
    private final FeedbackService feedbackService;
    private final RevenueReportService revenueReportService;

    // Supplier queries
    @QueryMapping
    public List<SupplierDTO> suppliers() {
        return supplierService.getAllSuppliers();
    }

    @QueryMapping
    public SupplierDTO supplier(@Argument Long id) {
        return supplierService.getSupplierById(id);
    }

    @QueryMapping
    public SupplierDTO supplierByCode(@Argument String code) {
        return supplierService.getSupplierByCode(code);
    }

    // Customer queries
    @QueryMapping
    public List<CustomerDTO> customers() {
        return customerService.getAllCustomers();
    }

    @QueryMapping
    public CustomerDTO customer(@Argument Long id) {
        return customerService.getCustomerById(id);
    }

    @QueryMapping
    public CustomerDTO customerByEmail(@Argument String email) {
        return customerService.getCustomerByEmail(email);
    }

    @QueryMapping
    public List<CustomerDTO> customersByLoyaltyTier(@Argument LoyaltyTier tier) {
        return customerService.getCustomersByLoyaltyTier(tier);
    }

    // Transaction queries
    @QueryMapping
    public List<SalesTransactionDTO> transactions(@Argument String startDate, @Argument String endDate) {
        if (startDate != null && endDate != null) {
            LocalDateTime start = LocalDateTime.parse(startDate, DateTimeFormatter.ISO_DATE_TIME);
            LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ISO_DATE_TIME);
            return transactionService.getTransactionsByDateRange(start, end);
        }
        return transactionService.getAllTransactions();
    }

    @QueryMapping
    public SalesTransactionDTO transaction(@Argument Long id) {
        return transactionService.getTransactionById(id);
    }

    @QueryMapping
    public SalesTransactionDTO transactionByNumber(@Argument String number) {
        return transactionService.getTransactionByNumber(number);
    }

    @QueryMapping
    public List<SalesTransactionDTO> transactionsByCustomer(@Argument Long customerId) {
        return transactionService.getTransactionsByCustomer(customerId);
    }

    // Feedback queries
    @QueryMapping
    public List<FeedbackDTO> feedback(@Argument Long productId) {
        if (productId != null) {
            return feedbackService.getFeedbackByProduct(productId);
        }
        return feedbackService.getAllFeedback();
    }

    @QueryMapping
    public FeedbackDTO feedbackById(@Argument Long id) {
        return feedbackService.getFeedbackById(id);
    }

    @QueryMapping
    public Double productRating(@Argument Long productId) {
        return feedbackService.getAverageRatingForProduct(productId);
    }

    // Revenue queries
    @QueryMapping
    public RevenueReportDTO dailyRevenue(@Argument String date) {
        LocalDate reportDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
        return revenueReportService.getDailyReport(reportDate);
    }

    @QueryMapping
    public RevenueReportDTO monthlyRevenue(@Argument Integer year, @Argument Integer month) {
        return revenueReportService.getMonthlyReport(year, month);
    }
}
