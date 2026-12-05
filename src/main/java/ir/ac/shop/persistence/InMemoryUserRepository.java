package ir.ac.shop.persistence;

import ir.ac.shop.model.User;
import ir.ac.shop.repository.UserRepository;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryUserRepository implements UserRepository {

    private final InMemoryStore store;

    public InMemoryUserRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(User user) {
        store.users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(store.users.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        UUID id = store.emailIndex.get(email);
        return id == null ? Optional.empty() : findById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return store.emailIndex.containsKey(email);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return store.phoneIndex.containsKey(phone);
    }

    @Override
    public void indexEmail(String email, UUID id) {
        store.emailIndex.put(email, id);
    }

    @Override
    public void indexPhone(String phone, UUID id) {
        store.phoneIndex.put(phone, id);
    }
}
