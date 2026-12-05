package ir.ac.shop.model;

import java.util.Objects;
import java.util.UUID;

public final class Product {

    private final UUID id;
    private String name;
    private String description;
    private Money price;
    private int stock;
    private boolean active = true;
    private UUID categoryId;
    private double averageRating;
    private int ratingCount;

    public Product(
            UUID id,
            String name,
            String description,
            Money price,
            int stock,
            UUID categoryId
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId");
        rename(name);
        changeDescription(description);
        changePrice(price);
        if (stock < 0) {
            throw new IllegalArgumentException("Negative stock is not allowed");
        }
        this.stock = stock;
        this.averageRating = 0.0;
        this.ratingCount = 0;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Money getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }
        this.name = newName.trim();
    }

    public void changeDescription(String newDescription) {
        this.description = Objects.requireNonNull(newDescription, "description").trim();
    }

    public void changePrice(Money newPrice) {
        this.price = Objects.requireNonNull(newPrice, "price");
    }

    public void changeCategory(UUID newCategoryId) {
        this.categoryId = Objects.requireNonNull(newCategoryId, "categoryId");
    }

    public void setStock(int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Negative stock is not allowed");
        }
        this.stock = newStock;
    }

    public void adjustStock(int delta) {
        long next = (long) stock + delta;
        if (next < 0 || next > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Insufficient or invalid stock");
        }
        stock = (int) next;
    }

    public void applyRatingStats(double average, int count) {
        if (count < 0 || average < 0 || average > 5) {
            throw new IllegalArgumentException("Invalid rating stats");
        }
        this.averageRating = average;
        this.ratingCount = count;
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }
}
