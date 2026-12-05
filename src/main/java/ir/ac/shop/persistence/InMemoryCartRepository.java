package ir.ac.shop.persistence;

import ir.ac.shop.model.Cart;
import ir.ac.shop.repository.CartRepository;

import java.util.Objects;
import java.util.UUID;

public final class InMemoryCartRepository implements CartRepository {

    private final InMemoryStore store;

    public InMemoryCartRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public Cart getOrCreate(UUID userId) {
        return store.carts.computeIfAbsent(userId, Cart::new);
    }
}
