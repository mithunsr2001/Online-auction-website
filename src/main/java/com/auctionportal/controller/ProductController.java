package com.auctionportal.controller;

import com.auctionportal.dto.ProductDto;
import com.auctionportal.model.Product;
import com.auctionportal.model.User;
import com.auctionportal.repository.UserRepository;
import com.auctionportal.repository.ProductRepository;
import com.auctionportal.model.Merchant;
import com.auctionportal.security.JwtUtil;
import com.auctionportal.service.ProductService;
import com.auctionportal.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/products")
public class ProductController {
    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private JwtUtil jwtUtils;

    @GetMapping
    public List<ProductDto> getAllProducts() {
        return productService.getAllActiveProducts().stream().map(product -> 
            new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStartingPrice(),
                product.getCurrentPrice(),
                product.getMinIncrement(),
                product.getMerchant().getId(),
                product.getMerchant().getName(),
                product.getAuctionStartTime(),
                product.getAuctionEndTime(),
                product.isActive(),
                product.getImageUrl()
            )
        ).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        
        ProductDto productDto = new ProductDto(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getStartingPrice(),
            product.getCurrentPrice(),
            product.getMinIncrement(),
            product.getMerchant().getId(),
            product.getMerchant().getName(),
            product.getAuctionStartTime(),
            product.getAuctionEndTime(),
            product.isActive(),
            product.getImageUrl()
        );
        return ResponseEntity.ok(productDto);
    }
    @PostMapping
    @PreAuthorize("hasRole('MERCHANT')")
    public ResponseEntity<?> createProduct(@RequestBody Product product,
                                           @RequestHeader("Authorization") String token) {

        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Invalid Authorization header format");
        }

        String email = jwtUtils.getUserNameFromJwtToken(token.substring(7));

        return userRepository.findByEmail(email)
                .map(user -> {
                    if (user instanceof Merchant merchant) {
                        product.setMerchant(merchant);
                        Product savedProduct = productService.saveProduct(product);
                        return ResponseEntity.ok(savedProduct);
                    } else {
                        return ResponseEntity.badRequest().body("Error: Only merchants can create products");
                    }
                })
                .orElseGet(() -> ResponseEntity
                        .badRequest()
                        .body("User not found with email: " + email));
    }

 // Get all active products
    @GetMapping("/active")
    public List<Product> getActiveProducts() {
        return productRepository.findByActiveTrue();
    }
    
    // Get active products that are still ongoing
    @GetMapping("/active/ongoing")
    public List<Product> getOngoingActiveProducts() {
        return productRepository.findByActiveTrueAndAuctionEndTimeAfter(LocalDateTime.now());
    }
    
    // Get active products that have ended (for admin processing)
    @GetMapping("/active/ended")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Product> getEndedActiveProducts() {
        return productRepository.findByActiveTrueAndAuctionEndTimeBefore(LocalDateTime.now());
    }
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('MERCHANT') or hasRole('ADMIN')")
    public ResponseEntity<?> activateProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        if (product.isActive()) {
            return ResponseEntity.badRequest().body("Product is already active");
        }

        product.setActive(true);
        product.setAuctionStartTime(LocalDateTime.now());
        productRepository.save(product);

        return ResponseEntity.ok(
            java.util.Map.of(
                "message", "Product activated successfully",
                "id", product.getId(),
                "active", product.isActive(),
                "auctionStartTime", product.getAuctionStartTime()
            )
        );
    }

    // Get products by merchant ID
    @GetMapping("/merchant/{merchantId}")
    public List<Product> getMerchantProducts(@PathVariable Long merchantId) {
        return productRepository.findByMerchantId(merchantId);
    }
    
    // Get active products by merchant ID
    @GetMapping("/merchant/{merchantId}/active")
    public List<Product> getActiveMerchantProducts(@PathVariable Long merchantId) {
        return productRepository.findByMerchantIdAndActiveTrue(merchantId);
    }

    // Get product by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
//        Optional<Product> product = productRepository.findById(id);
//        return product.map(ResponseEntity::ok)
//                     .orElse(ResponseEntity.notFound().build());
//    }
//    
    // Search products by name
    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String name) {
        return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(name);
    }
    
    // Get products by price range
    @GetMapping("/filter/price")
    public List<Product> filterProductsByPrice(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        return productRepository.findByCurrentPriceBetweenAndActiveTrue(minPrice, maxPrice);
    }
    
    // Additional endpoint: Get featured products (most bids or highest price)
    @GetMapping("/featured")
    public List<Product> getFeaturedProducts() {
        // For now, return recently created active products
        // You can enhance this later with more complex logic
        List<Product> activeProducts = productRepository.findByActiveTrue();
        return activeProducts.stream()
                .sorted((p1, p2) -> p2.getAuctionStartTime().compareTo(p1.getAuctionStartTime()))
                .limit(10)
                .collect(java.util.stream.Collectors.toList());
    }

    
}