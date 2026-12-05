package ir.ac.shop.repository;

import ir.ac.shop.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    void save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    void indexEmail(String email, UUID id);

    void indexPhone(String phone, UUID id);
}
