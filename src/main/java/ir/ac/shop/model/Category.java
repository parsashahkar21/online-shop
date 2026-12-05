package ir.ac.shop.model;

import java.util.Objects;
import java.util.UUID;

public record Category(UUID id, String name) {

    public Category {
        Objects.requireNonNull(id, "id");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }
        name = name.trim();
    }
}
