package com.bank.relationships;

import java.util.Objects;

/**
 * Bank customer entity demonstrating:
 * <ul>
 *   <li><b>Composition</b>: owns an immutable {@link Address} value object.</li>
 *   <li><b>Constructor Chaining</b>: overloaded constructors delegating via {@code this(...)}.</li>
 *   <li><b>Aggregation</b>: registered in {@link Bank} while maintaining an independent lifecycle.</li>
 * </ul>
 */
public class Customer {

    private final String customerId;
    private final String fullName;
    private final String email;
    private Address address;

    /** Overloaded constructor with a default branch address via constructor chaining. */
    public Customer(String customerId, String fullName, String email) {
        this(customerId, fullName, email, new Address("100 Main Street", "Austin", "78701", "USA"));
    }

    public Customer(String customerId, String fullName, String email, Address address) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be blank");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be blank");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        Objects.requireNonNull(address, "Address must not be null");
        this.customerId = customerId.trim();
        this.fullName = fullName.trim();
        this.email = email.trim();
        this.address = address;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public Address getAddress() {
        return address;
    }

    public void updateAddress(Address newAddress) {
        this.address = Objects.requireNonNull(newAddress, "Address must not be null");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Customer other)) {
            return false;
        }
        return customerId.equals(other.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }

    @Override
    public String toString() {
        return "Customer{id='" + customerId + "', name='" + fullName
                + "', email='" + email + "', address='" + address + "'}";
    }
}
