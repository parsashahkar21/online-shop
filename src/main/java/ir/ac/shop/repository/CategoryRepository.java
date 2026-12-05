package ir.ac.shop.repository;

import ir.ac.shop.model.Category;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {
    void save(Category category);

    Optional<Category> findById(UUID id);

    Collection<Category> findAll();
}
