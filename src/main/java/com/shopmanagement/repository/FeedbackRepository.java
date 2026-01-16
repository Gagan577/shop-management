package com.shopmanagement.repository;

import com.shopmanagement.entity.Feedback;
import com.shopmanagement.entity.Feedback.FeedbackStatus;
import com.shopmanagement.entity.Feedback.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    List<Feedback> findByCustomerId(Long customerId);
    
    List<Feedback> findByProductId(Long productId);
    
    List<Feedback> findByStatus(FeedbackStatus status);
    
    List<Feedback> findByFeedbackType(FeedbackType feedbackType);
    
    List<Feedback> findByRating(Integer rating);
    
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.product.id = :productId")
    Double getAverageRatingForProduct(@Param("productId") Long productId);
    
    @Query("SELECT f FROM Feedback f WHERE f.isVerifiedPurchase = true AND f.product.id = :productId")
    List<Feedback> findVerifiedReviewsForProduct(@Param("productId") Long productId);
    
    @Query("SELECT f.rating, COUNT(f) FROM Feedback f WHERE f.product.id = :productId GROUP BY f.rating")
    List<Object[]> getRatingDistributionForProduct(@Param("productId") Long productId);
}
