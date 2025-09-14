// AdminController.java
package com.auctionportal.controller;

import com.auctionportal.model.Merchant;
import com.auctionportal.repository.MerchantRepository;
import com.auctionportal.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private EmailService emailService;

    @GetMapping("/merchants/pending")
    public List<Merchant> getPendingMerchants() {
        return merchantRepository.findByApproved(false);
    }

    @PostMapping("/merchants/{id}/approve")
    public ResponseEntity<?> approveMerchant(@PathVariable Long id) {
        Optional<Merchant> merchantOptional = merchantRepository.findById(id);
        if (merchantOptional.isPresent()) {
            Merchant merchant = merchantOptional.get();
            merchant.setApproved(true);
            merchantRepository.save(merchant);

            // Send approval email to merchant
            emailService.sendSimpleMessage(merchant.getEmail(), 
                    "Your Merchant Account Has Been Approved", 
                    "Dear " + merchant.getName() + ",\n\n" +
                    "Your merchant account has been approved. You can now login and start listing products.\n\n" +
                    "Best regards,\nAuction Portal Team");

            return ResponseEntity.ok("Merchant approved successfully!");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/merchants/{id}/reject")
    public ResponseEntity<?> rejectMerchant(@PathVariable Long id) {
        Optional<Merchant> merchantOptional = merchantRepository.findById(id);
        if (merchantOptional.isPresent()) {
            Merchant merchant = merchantOptional.get();
            
            // Send rejection email to merchant
            emailService.sendSimpleMessage(merchant.getEmail(), 
                    "Your Merchant Account Application", 
                    "Dear " + merchant.getName() + ",\n\n" +
                    "We regret to inform you that your merchant account application has been rejected.\n\n" +
                    "Best regards,\nAuction Portal Team");

            merchantRepository.delete(merchant);
            return ResponseEntity.ok("Merchant rejected and deleted successfully!");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}