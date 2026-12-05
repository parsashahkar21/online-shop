package ir.ac.shop.service;

import ir.ac.shop.model.Product;
import ir.ac.shop.model.Review;
import ir.ac.shop.model.Role;
import ir.ac.shop.model.User;
import ir.ac.shop.repository.ReviewRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ReviewService {

    private final ReviewRepository reviews;
    private final UserService users;
    private final ProductService products;
    private final PurchaseVerifier purchaseVerifier;

    public ReviewService(
            ReviewRepository reviews,
            UserService users,
            ProductService products,
            PurchaseVerifier purchaseVerifier
    ) {
        this.reviews = Objects.requireNonNull(reviews, "reviews");
        this.users = Objects.requireNonNull(users, "users");
        this.products = Objects.requireNonNull(products, "products");
        this.purchaseVerifier = Objects.requireNonNull(purchaseVerifier, "purchaseVerifier");
    }

    public Review submit(
            UUID userId,
            UUID productId,
            int rating,
            String comment
    ) {
        User user = users.require(userId);
        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Customer only");
        }
        products.require(productId);

        if (!purchaseVerifier.userPurchasedProduct(userId, productId)) {
            throw new IllegalStateException("You must purchase the product before reviewing");
        }

        if (reviews.existsByUserAndProduct(userId, productId)) {
            throw new IllegalStateException("You already reviewed this product");
        }

        Review review = new Review(
                UUID.randomUUID(),
                userId,
                productId,
                user.getName(),
                rating,
                comment
        );
        reviews.save(review);
        refreshProductRating(productId);
        return review;
    }

    public List<Review> byProduct(UUID productId) {
        products.require(productId);
        return reviews.findByProductId(productId);
    }

    private void refreshProductRating(UUID productId) {
        List<Review> productReviews = byProduct(productId);
        Product product = products.require(productId);
        if (productReviews.isEmpty()) {
            product.applyRatingStats(0.0, 0);
            return;
        }
        double average = productReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        product.applyRatingStats(average, productReviews.size());
    }
}
