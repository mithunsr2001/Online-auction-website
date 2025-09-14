// UserService.java
package com.auctionportal.service;

import com.auctionportal.model.*;
import com.auctionportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public User createCustomer(String email, String password, String name, String address, String phone) {
        Customer customer = new Customer(email, encoder.encode(password), name, address, phone);
        return userRepository.save(customer);
    }

    public User createMerchant(String email, String password, String name, String gstin, String address) {
        Merchant merchant = new Merchant(email, encoder.encode(password), name, gstin, address);
        return userRepository.save(merchant);
    }

    public User createAdmin(String email, String password, String name) {
        User admin = new User(email, encoder.encode(password), name, Role.ROLE_ADMIN);
        return userRepository.save(admin);
    }
}