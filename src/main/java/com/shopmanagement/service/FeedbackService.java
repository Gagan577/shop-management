package com.shopmanagement.service;

import com.shopmanagement.dto.FeedbackDTO;
import com.shopmanagement.entity.Customer;
import com.shopmanagement.entity.Feedback;
import com.shopmanagement.entity.Feedback.FeedbackStatus;
import com.shopmanagement.entity.Product;
import com.shopmanagement.entity.SalesTransaction;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.CustomerRepository;
import com.shopmanagement.repository.FeedbackRepository;
import com.shopmanagement.repository.ProductRepository;
import com.shopmanagement.repository.SalesTransactionRepository;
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
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final SalesTransactionRepository transactionRepository;

    public List<FeedbackDTO> getAllFeedback() {
        return feedbackRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public FeedbackDTO getFeedbackById(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        return convertToDTO(feedback);
    }

    public FeedbackDTO createFeedback(FeedbackDTO dto) {
        log.info("Creating new feedback from customer id: {}", dto.getCustomerId());
        
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + dto.getCustomerId()));
        
        Feedback feedback = new Feedback();
        feedback.setCustomer(customer);
        feedback.setRating(dto.getRating());
        feedback.setTitle(dto.getTitle());
        feedback.setComment(dto.getComment());
        feedback.setFeedbackType(dto.getFeedbackType());
        feedback.setStatus(FeedbackStatus.PENDING);
        
        if (dto.getProductId() != null) {
            Product product = productRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + dto.getProductId()));
            feedback.setProduct(product);
        }
        
        if (dto.getTransactionId() != null) {
            SalesTransaction transaction = transactionRepository.findById(dto.getTransactionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + dto.getTransactionId()));
            feedback.setTransaction(transaction);
            feedback.setIsVerifiedPurchase(true);
        } else {
            feedback.setIsVerifiedPurchase(false);
        }
        
        Feedback savedFeedback = feedbackRepository.save(feedback);
        log.info("Created feedback with id: {}", savedFeedback.getId());
        
        return convertToDTO(savedFeedback);
    }

    public FeedbackDTO updateFeedback(Long id, FeedbackDTO dto) {
        log.info("Updating feedback with id: {}", id);
        
        Feedback existingFeedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        existingFeedback.setRating(dto.getRating());
        existingFeedback.setTitle(dto.getTitle());
        existingFeedback.setComment(dto.getComment());
        existingFeedback.setFeedbackType(dto.getFeedbackType());
        
        Feedback savedFeedback = feedbackRepository.save(existingFeedback);
        log.info("Updated feedback with id: {}", savedFeedback.getId());
        
        return convertToDTO(savedFeedback);
    }

    public FeedbackDTO respondToFeedback(Long id, String response) {
        log.info("Responding to feedback with id: {}", id);
        
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        feedback.setResponse(response);
        feedback.setResponseDate(LocalDateTime.now());
        feedback.setStatus(FeedbackStatus.RESPONDED);
        
        Feedback savedFeedback = feedbackRepository.save(feedback);
        return convertToDTO(savedFeedback);
    }

    public FeedbackDTO markAsReviewed(Long id) {
        log.info("Marking feedback as reviewed with id: {}", id);
        
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        feedback.setStatus(FeedbackStatus.REVIEWED);
        
        Feedback savedFeedback = feedbackRepository.save(feedback);
        return convertToDTO(savedFeedback);
    }

    public FeedbackDTO resolveFeedback(Long id) {
        log.info("Resolving feedback with id: {}", id);
        
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        feedback.setStatus(FeedbackStatus.RESOLVED);
        
        Feedback savedFeedback = feedbackRepository.save(feedback);
        return convertToDTO(savedFeedback);
    }

    public void deleteFeedback(Long id) {
        log.info("Deleting feedback with id: {}", id);
        
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        
        feedbackRepository.delete(feedback);
        log.info("Deleted feedback with id: {}", id);
    }

    public List<FeedbackDTO> getFeedbackByCustomer(Long customerId) {
        return feedbackRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FeedbackDTO> getFeedbackByProduct(Long productId) {
        return feedbackRepository.findByProductId(productId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FeedbackDTO> getVerifiedReviewsForProduct(Long productId) {
        return feedbackRepository.findVerifiedReviewsForProduct(productId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FeedbackDTO> getFeedbackByStatus(FeedbackStatus status) {
        return feedbackRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Double getAverageRatingForProduct(Long productId) {
        return feedbackRepository.getAverageRatingForProduct(productId);
    }

    private FeedbackDTO convertToDTO(Feedback feedback) {
        return FeedbackDTO.builder()
                .id(feedback.getId())
                .customerId(feedback.getCustomer().getId())
                .customerName(feedback.getCustomer().getFullName())
                .productId(feedback.getProduct() != null ? feedback.getProduct().getId() : null)
                .productName(feedback.getProduct() != null ? feedback.getProduct().getName() : null)
                .transactionId(feedback.getTransaction() != null ? feedback.getTransaction().getId() : null)
                .rating(feedback.getRating())
                .title(feedback.getTitle())
                .comment(feedback.getComment())
                .feedbackType(feedback.getFeedbackType())
                .status(feedback.getStatus())
                .response(feedback.getResponse())
                .responseDate(feedback.getResponseDate())
                .isVerifiedPurchase(feedback.getIsVerifiedPurchase())
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}
