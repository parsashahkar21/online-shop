package ir.ac.shop.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID id;
    private final String email;
    private final String phone;
    private String name;
    private String passwordHash;
    private final Role role;
    private boolean active = true;
    private final List<Address> addresses = new ArrayList<>();

    public User(
            UUID id,
            String email,
            String phone,
            String name,
            String passwordHash,
            Role role
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.email = normalizeEmail(email);
        this.phone = normalizePhone(phone);
        this.name = requireName(name);
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.role = Objects.requireNonNull(role, "role");
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getName() {
        return name;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public List<Address> getAddresses() {
        return List.copyOf(addresses);
    }

    public void rename(String newName) {
        this.name = requireName(newName);
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash, "passwordHash");
    }

    public void addAddress(Address address) {
        addresses.add(Objects.requireNonNull(address, "address"));
    }

    public void updateAddress(int index, Address address) {
        requireAddressIndex(index);
        addresses.set(index, Objects.requireNonNull(address, "address"));
    }

    public void removeAddress(int index) {
        requireAddressIndex(index);
        addresses.remove(index);
    }

    public Address getAddress(int index) {
        requireAddressIndex(index);
        return addresses.get(index);
    }

    public void deactivate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    private void requireAddressIndex(int index) {
        if (index < 0 || index >= addresses.size()) {
            throw new IllegalArgumentException("Address index out of range");
        }
    }

    private static String requireName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        return value.trim();
    }

    private static String normalizeEmail(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizePhone(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Phone is required");
        }
        String digits = value.trim().replaceAll("\\s+", "");
        if (!digits.matches("^\\+?[0-9]{8,15}$")) {
            throw new IllegalArgumentException("Phone must be 8-15 digits");
        }
        return digits;
    }
}
