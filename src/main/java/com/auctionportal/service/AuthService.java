package com.auctionportal.service;

import com.auctionportal.model.User;
import com.auctionportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService implements UserDetailsService {
    
    @Autowired
    UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("=== AUTH SERVICE DEBUG ===");
        System.out.println("Looking for user with email: " + email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    System.out.println("❌ USER NOT FOUND in database: " + email);
                    return new UsernameNotFoundException("User Not Found with email: " + email);
                });

        System.out.println("✅ USER FOUND: " + user.getEmail());
        System.out.println("User ID: " + user.getId());
        System.out.println("User Name: " + user.getName());
        System.out.println("User Role: " + user.getRole());
        System.out.println("User Password (hashed): " + user.getPassword());
        System.out.println("==========================");
        
        return UserPrincipal.create(user);
    }
}