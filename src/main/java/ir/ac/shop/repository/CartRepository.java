package ir.ac.shop.repository;

import ir.ac.shop.model.Cart;

import java.util.UUID;

public interface CartRepository {
    Cart getOrCreate(UUID userId);
}
