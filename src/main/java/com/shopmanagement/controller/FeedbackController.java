package com.shopmanagement.controller;

import com.shopmanagement.dto.FeedbackDTO;
import com.shopmanagement.entity.Feedback.FeedbackStatus;
import com.shopmanagement.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/feedback")
@RequiredArgsConstructor
@Tag(name = "Customer Feedback/Reviews", description = "Customer feedback and review management APIs")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    @Operation(summary = "Get all feedback", description = "Retrieve a list of all feedback")
    public ResponseEntity<List<FeedbackDTO>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get feedback by ID", description = "Retrieve feedback by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feedback found"),
            @ApiResponse(responseCode = "404", description = "Feedback not found")
    })
    public ResponseEntity<FeedbackDTO> getFeedbackById(
            @Parameter(description = "Feedback ID") @PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getFeedbackById(id));
    }

    @PostMapping
    @Operation(summary = "Create feedback", description = "Submit new customer feedback")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Feedback created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<FeedbackDTO> createFeedback(@Valid @RequestBody FeedbackDTO feedbackDTO) {
        FeedbackDTO createdFeedback = feedbackService.createFeedback(feedbackDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFeedback);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update feedback", description = "Update existing feedback")
    public ResponseEntity<FeedbackDTO> updateFeedback(
            @Parameter(description = "Feedback ID") @PathVariable Long id,
            @Valid @RequestBody FeedbackDTO feedbackDTO) {
        return ResponseEntity.ok(feedbackService.updateFeedback(id, feedbackDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete feedback", description = "Delete feedback")
    public ResponseEntity<Void> deleteFeedback(
            @Parameter(description = "Feedback ID") @PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/respond")
    @Operation(summary = "Respond to feedback", description = "Add a response to customer feedback")
    public ResponseEntity<FeedbackDTO> respondToFeedback(
            @Parameter(description = "Feedback ID") @PathVariable Long id,
            @Parameter(description = "Response text") @RequestBody String response) {
        return ResponseEntity.ok(feedbackService.respondToFeedback(id, response));
    }

    @PostMapping("/{id}/review")
    @Operation(summary = "Mark as reviewed", description = "Mark feedback as reviewed")
    public ResponseEntity<FeedbackDTO> markAsReviewed(
            @Parameter(description = "Feedback ID") @PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.markAsReviewed(id));
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "Resolve feedback", description = "Mark feedback as resolved")
    public ResponseEntity<FeedbackDTO> resolveFeedback(
            @Parameter(description = "Feedback ID") @PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.resolveFeedback(id));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get feedback by customer", description = "Retrieve feedback from a specific customer")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByCustomer(customerId));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get feedback by product", description = "Retrieve feedback for a specific product")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByProduct(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByProduct(productId));
    }

    @GetMapping("/product/{productId}/verified")
    @Operation(summary = "Get verified reviews", description = "Get verified purchase reviews for a product")
    public ResponseEntity<List<FeedbackDTO>> getVerifiedReviewsForProduct(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        return ResponseEntity.ok(feedbackService.getVerifiedReviewsForProduct(productId));
    }

    @GetMapping("/product/{productId}/rating")
    @Operation(summary = "Get average rating", description = "Get average rating for a product")
    public ResponseEntity<Double> getAverageRatingForProduct(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        return ResponseEntity.ok(feedbackService.getAverageRatingForProduct(productId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get feedback by status", description = "Retrieve feedback by status")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByStatus(
            @Parameter(description = "Feedback status") @PathVariable FeedbackStatus status) {
        return ResponseEntity.ok(feedbackService.getFeedbackByStatus(status));
    }
}
