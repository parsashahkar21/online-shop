package ir.ac.shop.persistence;

import ir.ac.shop.model.PasswordResetToken;
import ir.ac.shop.repository.PasswordResetTokenRepository;

import java.util.Objects;
import java.util.Optional;

public final class InMemoryPasswordResetTokenRepository implements PasswordResetTokenRepository {

    private final InMemoryStore store;

    public InMemoryPasswordResetTokenRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(String email, PasswordResetToken token) {
        store.resetTokens.put(email, token);
    }

    @Override
    public Optional<PasswordResetToken> findByEmail(String email) {
        return Optional.ofNullable(store.resetTokens.get(email));
    }

    @Override
    public void deleteByEmail(String email) {
        store.resetTokens.remove(email);
    }
}
