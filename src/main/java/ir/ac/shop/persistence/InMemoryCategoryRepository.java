package ir.ac.shop.persistence;

import ir.ac.shop.model.Category;
import ir.ac.shop.repository.CategoryRepository;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryCategoryRepository implements CategoryRepository {

    private final InMemoryStore store;

    public InMemoryCategoryRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(Category category) {
        store.categories.put(category.id(), category);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return Optional.ofNullable(store.categories.get(id));
    }

    @Override
    public Collection<Category> findAll() {
        return List.copyOf(store.categories.values());
    }
}
