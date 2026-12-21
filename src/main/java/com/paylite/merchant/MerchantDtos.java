package com.paylite.merchant;

import java.time.Instant;
import java.util.UUID;

public class MerchantDtos {

	private MerchantDtos() {

	}

	public record CreateMerchantRequest(String name, String email) {

	}

	public record MerchantResponse(UUID id, String name, String email, String status, Instant createdAt) {
		static MerchantResponse from(Merchant m) {
			return new MerchantResponse(m.getId(), m.getName(), m.getEmail(), m.getStatus().name(), m.getCreatedAt());
		}
	}
}
