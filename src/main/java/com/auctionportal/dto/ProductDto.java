// ProductDto.java
package com.auctionportal.dto;

import java.time.LocalDateTime;

public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private Double startingPrice;
    private Double currentPrice;
    private Double minIncrement;
    private Long merchantId;
    private String merchantName;
    private LocalDateTime auctionStartTime;
    private LocalDateTime auctionEndTime;
    private boolean active;
    private String imageUrl;

    // Constructors, Getters and Setters
    public ProductDto() {}
    
    public ProductDto(Long id, String name, String description, Double startingPrice, Double currentPrice, 
                     Double minIncrement, Long merchantId, String merchantName, LocalDateTime auctionStartTime, 
                     LocalDateTime auctionEndTime, boolean active, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startingPrice = startingPrice;
        this.currentPrice = currentPrice;
        this.minIncrement = minIncrement;
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.auctionStartTime = auctionStartTime;
        this.auctionEndTime = auctionEndTime;
        this.active = active;
        this.imageUrl = imageUrl;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getStartingPrice() { return startingPrice; }
    public void setStartingPrice(Double startingPrice) { this.startingPrice = startingPrice; }
    public Double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }
    public Double getMinIncrement() { return minIncrement; }
    public void setMinIncrement(Double minIncrement) { this.minIncrement = minIncrement; }
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public LocalDateTime getAuctionStartTime() { return auctionStartTime; }
    public void setAuctionStartTime(LocalDateTime auctionStartTime) { this.auctionStartTime = auctionStartTime; }
    public LocalDateTime getAuctionEndTime() { return auctionEndTime; }
    public void setAuctionEndTime(LocalDateTime auctionEndTime) { this.auctionEndTime = auctionEndTime; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}