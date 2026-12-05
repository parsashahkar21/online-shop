package ir.ac.shop.service;

import ir.ac.shop.model.Address;
import ir.ac.shop.model.PasswordResetToken;
import ir.ac.shop.model.Role;
import ir.ac.shop.model.User;
import ir.ac.shop.repository.PasswordResetTokenRepository;
import ir.ac.shop.repository.UserRepository;
import ir.ac.shop.security.PasswordHasher;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class UserService {

    private final UserRepository users;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordHasher passwordHasher;
    private final SecureRandom random = new SecureRandom();

    public UserService(
            UserRepository users,
            PasswordResetTokenRepository resetTokens,
            PasswordHasher passwordHasher
    ) {
        this.users = Objects.requireNonNull(users, "users");
        this.resetTokens = Objects.requireNonNull(resetTokens, "resetTokens");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
    }

    public User register(
            String email,
            String phone,
            String name,
            String password,
            Role role
    ) {
        String emailKey = normalizeEmail(email);
        String phoneKey = normalizePhone(phone);
        validatePassword(password);

        if (users.existsByEmail(emailKey)) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (users.existsByPhone(phoneKey)) {
            throw new IllegalArgumentException("Phone already exists");
        }

        User user = new User(
                UUID.randomUUID(),
                emailKey,
                phoneKey,
                name,
                passwordHasher.hash(password),
                role
        );
        users.save(user);
        users.indexEmail(emailKey, user.getId());
        users.indexPhone(phoneKey, user.getId());
        return user;
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email and password are required");
        }

        User user = users.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!user.isActive() || !passwordHasher.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return user;
    }

    public User require(UUID id) {
        User user = users.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown or inactive user"));
        if (!user.isActive()) {
            throw new IllegalArgumentException("Unknown or inactive user");
        }
        return user;
    }

    public User viewProfile(UUID id) {
        return require(id);
    }

    public void updateProfile(UUID id, String newName) {
        require(id).rename(newName);
    }

    public void changePassword(UUID id, String currentPassword, String newPassword) {
        User user = require(id);
        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        validatePassword(newPassword);
        user.changePasswordHash(passwordHasher.hash(newPassword));
    }

    public String requestPasswordReset(String email) {
        User user = users.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException("Unknown email"));
        user = require(user.getId());
        String code = String.format("%06d", random.nextInt(1_000_000));
        PasswordResetToken token = new PasswordResetToken(
                user.getId(),
                code,
                Instant.now().plus(15, ChronoUnit.MINUTES)
        );
        resetTokens.save(user.getEmail(), token);
        return code;
    }

    public void resetPassword(String email, String code, String newPassword) {
        String emailKey = normalizeEmail(email);
        PasswordResetToken token = resetTokens.findByEmail(emailKey)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset code"));
        if (!token.isValid(code, Instant.now())) {
            throw new IllegalArgumentException("Invalid or expired reset code");
        }
        validatePassword(newPassword);
        User user = require(token.getUserId());
        user.changePasswordHash(passwordHasher.hash(newPassword));
        token.markUsed();
        resetTokens.deleteByEmail(emailKey);
    }

    public void addAddress(UUID userId, Address address) {
        require(userId).addAddress(address);
    }

    public void updateAddress(UUID userId, int index, Address address) {
        require(userId).updateAddress(index, address);
    }

    public void removeAddress(UUID userId, int index) {
        require(userId).removeAddress(index);
    }

    public List<Address> listAddresses(UUID userId) {
        return require(userId).getAddresses();
    }

    public void deactivate(UUID id) {
        require(id).deactivate();
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Valid email is required");
        }
        String key = email.trim().toLowerCase(Locale.ROOT);
        if (!key.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        return key;
    }

    private static String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone is required");
        }
        return phone.trim().replaceAll("\\s+", "");
    }
}
