package ir.ac.shop.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Review {

    public static final int MAX_COMMENT_LENGTH = 500;

    private final UUID id;
    private final UUID userId;
    private final UUID productId;
    private final String authorName;
    private final int rating;
    private final String comment;
    private final Instant createdAt;

    public Review(
            UUID id,
            UUID userId,
            UUID productId,
            String authorName,
            int rating,
            String comment
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.userId = Objects.requireNonNull(userId, "userId");
        this.productId = Objects.requireNonNull(productId, "productId");
        if (authorName == null || authorName.isBlank()) {
            throw new IllegalArgumentException("Author name is required");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        String text = comment == null ? "" : comment.trim();
        if (text.length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException(
                    "Comment must be at most " + MAX_COMMENT_LENGTH + " characters"
            );
        }
        this.authorName = authorName.trim();
        this.rating = rating;
        this.comment = text;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
