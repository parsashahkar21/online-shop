package ir.ac.shop.repository;

import ir.ac.shop.model.Order;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    void save(Order order);

    Optional<Order> findById(UUID id);

    List<Order> findByUserId(UUID userId);

    Collection<Order> findAll();
}
