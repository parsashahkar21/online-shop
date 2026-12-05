package ir.ac.shop.model;

import java.util.UUID;

public final class ProductQuery {

    private String keyword;
    private UUID categoryId;
    private Money minPrice;
    private Money maxPrice;
    private Double minRating;
    private SortBy sortBy = SortBy.NAME;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        if (keyword != null && keyword.length() > 100) {
            throw new IllegalArgumentException("Search keyword must be at most 100 characters");
        }
        this.keyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public Money getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Money minPrice) {
        this.minPrice = minPrice;
    }

    public Money getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Money maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Double getMinRating() {
        return minRating;
    }

    public void setMinRating(Double minRating) {
        if (minRating != null && (minRating < 1 || minRating > 5)) {
            throw new IllegalArgumentException("Minimum rating must be between 1 and 5");
        }
        this.minRating = minRating;
    }

    public SortBy getSortBy() {
        return sortBy;
    }

    public void setSortBy(SortBy sortBy) {
        this.sortBy = sortBy == null ? SortBy.NAME : sortBy;
    }
}
