package com.shopmanagement.dto;

import com.shopmanagement.entity.Feedback.FeedbackStatus;
import com.shopmanagement.entity.Feedback.FeedbackType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackDTO {
    
    private Long id;
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    private String customerName;
    
    private Long productId;
    private String productName;
    
    private Long transactionId;
    
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must not exceed 5")
    private Integer rating;
    
    @Size(max = 100, message = "Title must not exceed 100 characters")
    private String title;
    
    @Size(max = 2000, message = "Comment must not exceed 2000 characters")
    private String comment;
    
    private FeedbackType feedbackType;
    
    private FeedbackStatus status;
    
    @Size(max = 1000, message = "Response must not exceed 1000 characters")
    private String response;
    
    private LocalDateTime responseDate;
    
    private Boolean isVerifiedPurchase;
    
    private LocalDateTime createdAt;
}
