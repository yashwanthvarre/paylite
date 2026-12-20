package com.paylite.merchant;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "merchants")
public class Merchant {

	@Id
	private UUID id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MerchantStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected Merchant() {

	}

	public Merchant(String name, String email, Instant now) {
		this.id = UUID.randomUUID();
		this.name = name;
		this.email = email.toLowerCase();
		this.status = MerchantStatus.ACTIVE;
		this.createdAt = now;
	}

	public UUID getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public MerchantStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
