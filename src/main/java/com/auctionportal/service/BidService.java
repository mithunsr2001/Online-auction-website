package com.auctionportal.service;

import com.auctionportal.model.Bid;
import com.auctionportal.model.Customer;
import com.auctionportal.model.Product;
import com.auctionportal.repository.BidRepository;
import com.auctionportal.repository.CustomerRepository;
import com.auctionportal.repository.ProductRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmailService emailService;

    public List<Bid> getBidsByProductId(Long productId) {
        return bidRepository.findByProductIdOrderByBidTimeDesc(productId);
    }

    public List<Bid> getBidsByCustomerId(Long customerId) {
        return bidRepository.findByCustomerId(customerId);
    }

    /**
     * Place a bid with concurrency safety.
     */
    @Transactional
    public Bid placeBid(Long productId, Long customerId, Double amount) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // 1. Check if product is active
        if (!product.isActive()) {
            throw new RuntimeException("Auction is not active");
        }

        // 2. Check auction time window
        LocalDateTime now = LocalDateTime.now();
        if (product.getAuctionStartTime() != null &&
            product.getAuctionStartTime().isAfter(now)) {
            throw new RuntimeException("Auction has not started yet");
        }
        if (product.getAuctionEndTime() != null &&
            product.getAuctionEndTime().isBefore(now)) {
            throw new RuntimeException("Auction has already ended");
        }

        // 3. Determine minimum acceptable bid
        double basePrice = (product.getCurrentPrice() != null)
                ? product.getCurrentPrice()
                : product.getStartingPrice();

        double minimumBid = basePrice + product.getMinIncrement();

        if (amount < minimumBid) {
            throw new RuntimeException("Bid must be at least ₹" + minimumBid);
        }

        try {
            // Update product price (optimistic lock will check @Version field)
            product.setCurrentPrice(amount);
            productRepository.saveAndFlush(product);

            // Save bid
            Bid bid = new Bid(product, customer, amount);
            Bid savedBid = bidRepository.save(bid);

            // Notify merchant by email
            try {
                emailService.sendSimpleMessage(
                        product.getMerchant().getEmail(),
                        "New Bid on Your Product",
                        "Your product '" + product.getName() +
                        "' has received a new bid of ₹" + amount
                );
            } catch (Exception e) {
                System.out.println("Failed to send email notification: " + e.getMessage());
            }

            return savedBid;
        } catch (OptimisticLockException e) {
            throw new RuntimeException("Another user placed a bid at the same time. Please try again.");
        }
    }
}
