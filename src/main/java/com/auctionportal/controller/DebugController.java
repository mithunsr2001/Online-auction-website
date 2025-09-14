package com.auctionportal.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @GetMapping("/encode")
    public String encodePassword(@RequestParam String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encodedPassword = encoder.encode(password);
        return "Original: " + password + " → Encoded: " + encodedPassword;
    }
    
    @GetMapping("/check")
    public String checkPassword(@RequestParam String rawPassword, @RequestParam String encodedPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        boolean matches = encoder.matches(rawPassword, encodedPassword);
        return "Password matches: " + matches;
    }
    
    @GetMapping("/test")
    public String testEndpoint() {
        return "Debug controller is working!";
    }
}