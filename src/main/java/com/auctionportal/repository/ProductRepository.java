package com.auctionportal.repository;

import com.auctionportal.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Find all active products
    List<Product> findByActiveTrue();
    
    // Find active products by specific merchant
    List<Product> findByMerchantIdAndActiveTrue(Long merchantId);
    
    // Find all products by merchant (active + inactive)
    List<Product> findByMerchantId(Long merchantId);
    
    // Find active auctions that haven't ended yet
    List<Product> findByActiveTrueAndAuctionEndTimeAfter(LocalDateTime currentTime);
    
    // Find active auctions that have ended (need to be processed)
    List<Product> findByActiveTrueAndAuctionEndTimeBefore(LocalDateTime currentTime);
    
    // Find products by name containing (for search functionality)
    List<Product> findByNameContainingIgnoreCaseAndActiveTrue(String name);
    
    // Find products by price range
    List<Product> findByCurrentPriceBetweenAndActiveTrue(Double minPrice, Double maxPrice);
}