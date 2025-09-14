// Merchant.java
package com.auctionportal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "merchants")
@PrimaryKeyJoinColumn(name = "user_id")
public class Merchant extends User {
    private String gstin;
    private String businessAddress;
    private boolean approved;

    public Merchant() {
        super();
        this.setRole(Role.ROLE_MERCHANT);
        this.approved = false;
    }

    public Merchant(String email, String password, String name, String gstin, String businessAddress) {
        super(email, password, name, Role.ROLE_MERCHANT);
        this.gstin = gstin;
        this.businessAddress = businessAddress;
        this.approved = false;
    }

    // Getters and Setters
    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }
    public String getBusinessAddress() { return businessAddress; }
    public void setBusinessAddress(String businessAddress) { this.businessAddress = businessAddress; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
}