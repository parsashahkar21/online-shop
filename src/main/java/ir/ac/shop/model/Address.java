package ir.ac.shop.model;

public record Address(String city, String street, String postalCode) {

    public Address {
        if (city == null || city.isBlank()
                || street == null || street.isBlank()
                || postalCode == null || postalCode.isBlank()) {
            throw new IllegalArgumentException("City, street and postal code are required");
        }
        city = city.trim();
        street = street.trim();
        postalCode = postalCode.trim();
    }

    @Override
    public String toString() {
        return city + ", " + street + ", " + postalCode;
    }
}
