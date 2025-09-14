// MerchantRepository.java
package com.auctionportal.repository;

import com.auctionportal.model.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    List<Merchant> findByApproved(boolean approved);
}