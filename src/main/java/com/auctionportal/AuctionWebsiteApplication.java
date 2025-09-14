package com.auctionportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.auctionportal.security.JwtUtil;

@SpringBootApplication
@EnableConfigurationProperties
@EnableScheduling
public class AuctionWebsiteApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuctionWebsiteApplication.class, args);
    }
}