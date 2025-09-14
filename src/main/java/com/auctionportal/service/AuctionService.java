package com.auctionportal.service;

import com.auctionportal.model.Bid;
import com.auctionportal.model.Product;
import com.auctionportal.repository.BidRepository;
import com.auctionportal.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuctionService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private BidRepository bidRepository;
    
    @Autowired
    private EmailService emailService;

    // Run every minute to check for ended auctions
    @Scheduled(fixedRate = 60000)
    public void checkEndedAuctions() {
        List<Product> activeProducts = productRepository.findByActiveTrue();
        LocalDateTime now = LocalDateTime.now();
        
        for (Product product : activeProducts) {
            if (product.getAuctionEndTime().isBefore(now)) {
                endAuction(product);
            }
        }
    }

    private void endAuction(Product product) {
        product.setActive(false);
        productRepository.save(product);
        
        // Get winning bid
        Optional<Bid> winningBid = bidRepository.findByProductIdOrderByBidTimeDesc(product.getId())
                .stream()
                .findFirst();
        
        if (winningBid.isPresent()) {
            Bid winner = winningBid.get();
            
            // Notify winner
            emailService.sendSimpleMessage(
                winner.getCustomer().getEmail(),
                "You Won the Auction!",
                "Congratulations! You won the auction for '" + product.getName() + 
                "' with a bid of ₹" + winner.getAmount() + 
                ". Please proceed with payment."
            );
            
            // Notify merchant
            emailService.sendSimpleMessage(
                product.getMerchant().getEmail(),
                "Auction Completed",
                "Your product '" + product.getName() + 
                "' has been sold for ₹" + winner.getAmount() + 
                " to " + winner.getCustomer().getName()
            );
            
            // TODO: Add payment link generation
        } else {
            // No bids - notify merchant
            emailService.sendSimpleMessage(
                product.getMerchant().getEmail(),
                "Auction Ended - No Bids",
                "Your auction for '" + product.getName() + 
                "' has ended with no bids."
            );
        }
    }
}