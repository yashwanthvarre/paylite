package com.paylite.merchant;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paylite.common.ConflictException;
import com.paylite.common.NotFoundException;

@Service
public class MerchantService {
	private final MerchantRepository merchants;
	private final Clock clock;

	public MerchantService(MerchantRepository merchants, Clock clock) {
		this.merchants = merchants;
		this.clock = clock;

	}

	@Transactional
	public Merchant create(String name, String email) {
		if (merchants.existsByEmail(email.toLowerCase())) {
			throw new ConflictException("a merchant with this email already exists");
		}
		return merchants.save(new Merchant(name, email, Instant.now(clock)));
	}

	@Transactional(readOnly = true)
	public Merchant get(UUID id) {
		return merchants.findById(id).orElseThrow(() -> new NotFoundException("merchant not found: " + id));
	}
}
