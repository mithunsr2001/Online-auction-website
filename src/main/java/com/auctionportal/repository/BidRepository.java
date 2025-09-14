// BidRepository.java
package com.auctionportal.repository;

import com.auctionportal.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByProductIdOrderByBidTimeDesc(Long productId);
    List<Bid> findByCustomerId(Long customerId);
    List<Bid> findByProductIdAndAmountGreaterThanEqual(Long productId, Double amount);
}