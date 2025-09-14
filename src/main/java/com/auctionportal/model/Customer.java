// Customer.java
package com.auctionportal.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {
    private String shippingAddress;
    private String phoneNumber;

    public Customer() {
        super();
        this.setRole(Role.ROLE_CUSTOMER);
    }

    public Customer(String email, String password, String name, String shippingAddress, String phoneNumber) {
        super(email, password, name, Role.ROLE_CUSTOMER);
        this.shippingAddress = shippingAddress;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}