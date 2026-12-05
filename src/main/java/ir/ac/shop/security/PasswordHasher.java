package ir.ac.shop.security;

public interface PasswordHasher {
    String hash(String rawPassword);

    default boolean matches(String rawPassword, String passwordHash) {
        return hash(rawPassword).equals(passwordHash);
    }
}
