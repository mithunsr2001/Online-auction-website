package com.auctionportal.controller;

import com.auctionportal.model.Bid;
import com.auctionportal.model.Product;
import com.auctionportal.repository.BidRepository;
import com.auctionportal.repository.ProductRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    @Value("${razorpay.key.id}")
    private String razorpayKeyId;
    
    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;
    
    @Autowired
    private BidRepository bidRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/create-order")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> createPaymentOrder(@RequestBody Map<String, Object> request) {
        try {
            Long bidId = Long.valueOf(request.get("bidId").toString());
            Optional<Bid> bidOpt = bidRepository.findById(bidId);
            
            if (bidOpt.isPresent()) {
                Bid bid = bidOpt.get();
                RazorpayClient razorpay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
                
                JSONObject orderRequest = new JSONObject();
                orderRequest.put("amount", bid.getAmount() * 100); // amount in paise
                orderRequest.put("currency", "INR");
                orderRequest.put("receipt", "order_rcptid_" + bidId);
                
                Order order = razorpay.orders.create(orderRequest);
                return ResponseEntity.ok(order.toString());
            }
            return ResponseEntity.badRequest().body("Bid not found");
            
        } catch (RazorpayException e) {
            return ResponseEntity.badRequest().body("Payment error: " + e.getMessage());
        }
    }

    @GetMapping("/order/{bidId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<?> getPaymentOrder(@PathVariable Long bidId) {
        Optional<Bid> bid = bidRepository.findById(bidId);
        if (bid.isPresent()) {
            // Return payment details
            return ResponseEntity.ok(bid.get());
        }
        return ResponseEntity.notFound().build();
    }
}