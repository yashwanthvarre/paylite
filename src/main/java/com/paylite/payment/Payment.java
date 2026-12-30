package com.paylite.payment;

import java.time.Instant;
import java.util.UUID;

import com.paylite.common.Money;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "payments")
public class Payment {
	@Id
	private UUID id;

	@Column(name = "merchant_id", nullable = false)
	private UUID merchantId;

	@Column(name = "amount_minor", nullable = false)
	private long amountMinor;

	@Column(name = "refunded_minor", nullable = false)
	private long refundedMinor;

	@Column(nullable = false)
	private String currency;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PaymentStatus status;

	@Column(name = "card_token", nullable = false)
	private String cardToken;

	private String description;

	@Column(name = "bank_reference")
	private String bankReference;

	@Column(name = "failure_code")
	private String failureCode;

	@Version
	private long version;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Payment() {
	}

	public static Payment start(UUID merchantId, Money amount, String cardToken, String description, Instant now)

	{
		if (amount.amountMinor() == 0) {
			throw new IllegalArgumentException("amount must be more than zero");
		}
		Payment p = new Payment();
		p.id = UUID.randomUUID();
		p.merchantId = merchantId;
		p.amountMinor = amount.amountMinor();
		p.currency = amount.currency();
		p.cardToken = cardToken;
		p.description = description;
		p.status = PaymentStatus.PROCESSING;
		p.createdAt = now;
		p.updatedAt = now;
		return p;
	}

	public void authorize(String bankReference, Instant now) {
		moveTo(PaymentStatus.AUTHORIZED, now);
		this.bankReference = bankReference;
	}

	public void fail(String failureCode, Instant now) {
		moveTo(PaymentStatus.FAILED, now);
		this.failureCode = failureCode;
	}

	public void cancel(Instant now) {
		moveTo(PaymentStatus.CANCELED, now);
	}

	public void capture(Instant now) {
		moveTo(PaymentStatus.CAPTURED, now);
	}

	public void refund(Money amount, Instant now) {
		Money remaining = getRemaining();
		if (status != PaymentStatus.CAPTURED && status != PaymentStatus.PARTIALLY_REFUNDED) {
			throw new InvalidStateTransitionException(status, PaymentStatus.REFUNDED);
		}
		if (amount.isGreaterThan(remaining)) {
			throw new RefundExceedsAmountException(amount, remaining);
		}
		refundedMinor = Math.addExact(refundedMinor, amount.amountMinor());
		moveTo(refundedMinor == amountMinor ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED, now);
	}

	private void moveTo(PaymentStatus next, Instant now) {
		if (!status.canMoveTo(next)) {
			throw new InvalidStateTransitionException(status, next);
		}
		this.status = next;
		this.updatedAt = now;
	}

	public UUID getId() {
		return id;
	}

	public UUID getMerchantId() {
		return merchantId;
	}

	public Money getAmount() {
		return Money.of(amountMinor, currency);
	}

	public Money getRefunded() {
		return Money.of(refundedMinor, currency);
	}

	public Money getRemaining() {
		return getAmount().minus(getRefunded());
	}

	public PaymentStatus getStatus() {
		return status;
	}

	public String getDescription() {
		return description;
	}

	public String getFailureCode() {
		return failureCode;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
