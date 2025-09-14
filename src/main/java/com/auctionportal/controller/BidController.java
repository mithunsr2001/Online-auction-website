package com.auctionportal.controller;

import com.auctionportal.model.Bid;
import com.auctionportal.service.BidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/bids")
public class BidController {
    
    @Autowired
    private BidService bidService;

    @GetMapping("/product/{productId}")
    public List<Bid> getBidsByProduct(@PathVariable Long productId) {
        return bidService.getBidsByProductId(productId);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public List<Bid> getBidsByCustomer(@PathVariable Long customerId) {
        return bidService.getBidsByCustomerId(customerId);
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> placeBid(@RequestBody Map<String, Object> bidRequest) {
        try {
            Long productId = Long.valueOf(bidRequest.get("productId").toString());
            Long customerId = Long.valueOf(bidRequest.get("customerId").toString());
            Double amount = Double.valueOf(bidRequest.get("amount").toString());

            Bid placedBid = bidService.placeBid(productId, customerId, amount);
            return ResponseEntity.ok(placedBid);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}