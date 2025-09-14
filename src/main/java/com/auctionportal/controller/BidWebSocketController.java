// src/main/java/com/auctionportal/controller/BidWebSocketController.java
package com.auctionportal.controller;

import com.auctionportal.model.Bid;
import com.auctionportal.service.BidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class BidWebSocketController {

    @Autowired
    private BidService bidService;

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @MessageMapping("/bid")
    public void receiveBid(Bid incomingBid) {
        try {
            Bid saved = bidService.placeBid(
                incomingBid.getProduct().getId(),
                incomingBid.getCustomer().getId(),
                incomingBid.getAmount()
            );

            simpMessagingTemplate.convertAndSend(
                "/topic/product/" + saved.getProduct().getId(),
                saved
            );
        } catch (RuntimeException e) {
            // send error message back to only the sender
            simpMessagingTemplate.convertAndSendToUser(
                incomingBid.getCustomer().getId().toString(),
                "/queue/errors",
                e.getMessage()
            );
        }
    }
}
