package com.bank.relationships;

import java.util.Objects;

/**
 * Immutable value object representing a customer's postal address.
 *
 * <p>Owned exclusively by {@link Customer} to demonstrate <b>Composition</b> (strong part-of lifecycle).
 */
public final class Address {

    private final String street;
    private final String city;
    private final String postalCode;
    private final String country;

    public Address(String street, String city, String postalCode, String country) {
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Street must not be blank");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City must not be blank");
        }
        this.street = street.trim();
        this.city = city.trim();
        this.postalCode = postalCode == null ? "" : postalCode.trim();
        this.country = (country == null || country.isBlank()) ? "USA" : country.trim();
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Address other)) {
            return false;
        }
        return street.equals(other.street)
                && city.equals(other.city)
                && postalCode.equals(other.postalCode)
                && country.equals(other.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, city, postalCode, country);
    }

    @Override
    public String toString() {
        return street + ", " + city + (postalCode.isEmpty() ? "" : " " + postalCode) + ", " + country;
    }
}
