package ir.ac.shop.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class PasswordResetToken {

    private final UUID userId;
    private final String code;
    private final Instant expiresAt;
    private boolean used;

    public PasswordResetToken(UUID userId, String code, Instant expiresAt) {
        this.userId = Objects.requireNonNull(userId, "userId");
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Reset code is required");
        }
        this.code = code.trim();
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt");
        this.used = false;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getCode() {
        return code;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isUsed() {
        return used;
    }

    public boolean isValid(String providedCode, Instant now) {
        return !used
                && code.equals(providedCode)
                && now.isBefore(expiresAt);
    }

    public void markUsed() {
        used = true;
    }
}
