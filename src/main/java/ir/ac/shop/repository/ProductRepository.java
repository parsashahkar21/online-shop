package ir.ac.shop.repository;

import ir.ac.shop.model.Product;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    void save(Product product);

    Optional<Product> findById(UUID id);

    Collection<Product> findAll();
}
