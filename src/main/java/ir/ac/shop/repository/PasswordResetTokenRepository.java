package ir.ac.shop.repository;

import ir.ac.shop.model.PasswordResetToken;

import java.util.Optional;

public interface PasswordResetTokenRepository {
    void save(String email, PasswordResetToken token);

    Optional<PasswordResetToken> findByEmail(String email);

    void deleteByEmail(String email);
}
