package com.paylite.ledger;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ledger_accounts")
public class LedgerAccount {

	@Id
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AccountType type;

	@Column(nullable = false)
	private String currency;

	@Column(name = "merchant_id")
	private UUID merchantId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected LedgerAccount() {

	}

	public LedgerAccount(AccountType type, UUID merchantId, String currency, Instant now) {
		this.id = UUID.randomUUID();
		this.type = type;
		this.merchantId = merchantId;
		this.currency = currency;
		this.createdAt = now;
	}

	public UUID getId() {
		return id;
	}

	public AccountType getType() {
		return type;
	}

	public UUID getMerchantId() {
		return merchantId;
	}

	public String getCurrency() {
		return currency;
	}

}
