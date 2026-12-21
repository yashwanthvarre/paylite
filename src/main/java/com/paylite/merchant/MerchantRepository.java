package com.paylite.merchant;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
	boolean existsByEmail(String email);
}
