package ir.ac.shop.persistence;

import ir.ac.shop.model.Product;
import ir.ac.shop.repository.ProductRepository;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryProductRepository implements ProductRepository {

    private final InMemoryStore store;

    public InMemoryProductRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(Product product) {
        store.products.put(product.getId(), product);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(store.products.get(id));
    }

    @Override
    public Collection<Product> findAll() {
        return List.copyOf(store.products.values());
    }
}
