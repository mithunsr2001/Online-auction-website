package com.auctionportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    private Double startingPrice;
    private Double currentPrice;
    private Double minIncrement;
    
    
    @ManyToOne
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;
    
    private LocalDateTime auctionStartTime;
    private LocalDateTime auctionEndTime;
    private Boolean active;
    private String imageUrl;

    // Add PrePersist method to set default values
    @PrePersist
    protected void onCreate() {
        if (auctionStartTime == null) {
            auctionStartTime = LocalDateTime.now();
        }
        if (currentPrice == null) {
            currentPrice = startingPrice;
        }
        if (active == null) {
            active = true; // Set to active by default
        }
    }

    // Add this constructor for easier creation
    public Product() {
        this.active = true;
        this.auctionStartTime = LocalDateTime.now();
    }

    // Update your existing constructor
    public Product(String name, String description, Double startingPrice, Double minIncrement, 
                  Merchant merchant, LocalDateTime auctionEndTime, String imageUrl) {
        this.name = name;
        this.description = description;
        this.startingPrice = startingPrice;
        this.currentPrice = startingPrice; // Set current price to starting price
        this.minIncrement = minIncrement;
        this.merchant = merchant;
        this.auctionStartTime = LocalDateTime.now(); // Set start time to now
        this.auctionEndTime = auctionEndTime;
        this.active = true; // Set active to true
        this.imageUrl = imageUrl;
    }

    // Your existing getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getStartingPrice() { return startingPrice; }
    public void setStartingPrice(Double startingPrice) { 
        this.startingPrice = startingPrice;
        if (this.currentPrice == null) {
            this.currentPrice = startingPrice;
        }
    }
    public Double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }
    public Double getMinIncrement() { return minIncrement; }
    public void setMinIncrement(Double minIncrement) { this.minIncrement = minIncrement; }
    public Merchant getMerchant() { return merchant; }
    public void setMerchant(Merchant merchant) { this.merchant = merchant; }
    public LocalDateTime getAuctionStartTime() { return auctionStartTime; }
    public void setAuctionStartTime(LocalDateTime auctionStartTime) { this.auctionStartTime = auctionStartTime; }
    public LocalDateTime getAuctionEndTime() { return auctionEndTime; }
    public void setAuctionEndTime(LocalDateTime auctionEndTime) { this.auctionEndTime = auctionEndTime; }
    public Boolean isActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}