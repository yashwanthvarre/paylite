package com.paylite.payment;

import java.time.Instant;
import java.util.UUID;

import com.paylite.common.Money;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "refunds")
public class Refund {
	@Id
	private UUID id;
	@Column(name = "payment_id", nullable = false)
	private UUID paymentId;
	@Column(name = "amount_minor", nullable = false)
	private long amountMinor;
	@Column(nullable = false)
	private String currency;
	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected Refund() {
	}

	public Refund(UUID paymentId, Money amount, Instant now) {
		this.id = UUID.randomUUID();
		this.paymentId = paymentId;
		this.amountMinor = amount.amountMinor();
		this.currency = amount.currency();
		this.createdAt = now;
	}

	public UUID getId() {
		return id;
	}
}
