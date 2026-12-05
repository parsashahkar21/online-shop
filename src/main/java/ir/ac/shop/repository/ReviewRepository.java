package ir.ac.shop.repository;

import ir.ac.shop.model.Review;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository {
    void save(Review review);

    List<Review> findByProductId(UUID productId);

    boolean existsByUserAndProduct(UUID userId, UUID productId);
}
