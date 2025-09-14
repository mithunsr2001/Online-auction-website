// MerchantNotApprovedException.java
package com.auctionportal.exception;

public class MerchantNotApprovedException extends RuntimeException {
    public MerchantNotApprovedException(String message) {
        super(message);
    }
}