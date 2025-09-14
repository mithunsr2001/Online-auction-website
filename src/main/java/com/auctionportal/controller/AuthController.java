package com.auctionportal.controller;

import com.auctionportal.dto.*;
import com.auctionportal.model.*;
import com.auctionportal.repository.UserRepository;
import com.auctionportal.security.JwtUtil;
import com.auctionportal.service.AuthService;
import com.auctionportal.service.EmailService;
import com.auctionportal.service.UserPrincipal;
import com.auctionportal.service.UserService;
import com.auctionportal.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserService userService;

    @Autowired
    AuthService authService;

    @Autowired
    JwtUtil jwtUtils;

    @Autowired
    EmailService emailService;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
        	Authentication authentication = authenticationManager.authenticate(
        	        new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        	SecurityContextHolder.getContext().setAuthentication(authentication);

        	UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();        
        	String jwt = jwtUtils.generateJwtToken(userDetails.getUsername());

        	User user = userRepository.findByEmail(userDetails.getEmail())
        	        .orElseThrow(() -> new UserNotFoundException("User not found with email: " + userDetails.getEmail()));

        	if (user instanceof Merchant merchant && !merchant.isApproved()) {
        	    throw new MerchantNotApprovedException("Merchant account is not approved yet!");
        	}

        	return ResponseEntity.ok(new JwtResponse(jwt, 
        	                                         userDetails.getId(), 
        	                                         userDetails.getEmail(), 
        	                                         user.getName(),
        	                                         user.getRole().name()));

        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userService.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body("Error: Email is already in use!");
        }

        try {
            // Create new user's account
            User user;
            if (signUpRequest.getRole().equalsIgnoreCase("customer")) {
                user = userService.createCustomer(signUpRequest.getEmail(), signUpRequest.getPassword(), 
                        signUpRequest.getName(), signUpRequest.getAddress(), signUpRequest.getPhone());
            } else if (signUpRequest.getRole().equalsIgnoreCase("merchant")) {
                user = userService.createMerchant(signUpRequest.getEmail(), signUpRequest.getPassword(), 
                        signUpRequest.getName(), signUpRequest.getGstin(), signUpRequest.getAddress());
                
                // Send notification to admin about new merchant registration
                emailService.sendSimpleMessage("admin@auctionportal.com", 
                        "New Merchant Registration", 
                        "A new merchant has registered: " + signUpRequest.getName() + 
                        ". Please review and approve their account.");
            } else {
                return ResponseEntity.badRequest().body("Error: Invalid role specified!");
            }

            return ResponseEntity.ok("User registered successfully!");
        } catch (Exception e) {
            throw new RuntimeException("Error during user registration: " + e.getMessage());
        }
    }
}