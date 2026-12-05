package ir.ac.shop.persistence;

import ir.ac.shop.model.Order;
import ir.ac.shop.repository.OrderRepository;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryOrderRepository implements OrderRepository {

    private final InMemoryStore store;

    public InMemoryOrderRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(Order order) {
        store.orders.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(store.orders.get(id));
    }

    @Override
    public List<Order> findByUserId(UUID userId) {
        return store.orders.values().stream()
                .filter(order -> order.getUserId().equals(userId))
                .toList();
    }

    @Override
    public Collection<Order> findAll() {
        return List.copyOf(store.orders.values());
    }
}
