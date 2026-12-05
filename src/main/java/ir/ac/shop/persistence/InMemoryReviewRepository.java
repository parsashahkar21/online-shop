package ir.ac.shop.persistence;

import ir.ac.shop.model.Review;
import ir.ac.shop.repository.ReviewRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class InMemoryReviewRepository implements ReviewRepository {

    private final InMemoryStore store;

    public InMemoryReviewRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(Review review) {
        store.reviews.put(review.getId(), review);
    }

    @Override
    public List<Review> findByProductId(UUID productId) {
        return store.reviews.values().stream()
                .filter(review -> review.getProductId().equals(productId))
                .toList();
    }

    @Override
    public boolean existsByUserAndProduct(UUID userId, UUID productId) {
        return store.reviews.values().stream().anyMatch(review ->
                review.getUserId().equals(userId) && review.getProductId().equals(productId)
        );
    }
}
