package com.paylite.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.paylite.common.Money;

class PaymentTest {

	private final Instant now = Instant.parse("2026-01-01T10:00:00Z");

	private Payment captured(long amount) {
		Payment p = Payment.start(UUID.randomUUID(), Money.of(amount, "INR"), "tok_visa_success", "candle", now);
		p.authorize("bank_1", now);
		p.capture(now);
		return p;
	}

	@Test
	void cannotCaptureBeforeAuthorization() {
		Payment p = Payment.start(UUID.randomUUID(), Money.of(1_000, "INR"), "tok_visa_success", null, now);

		assertThatThrownBy(() -> p.capture(now)).isInstanceOf(InvalidStateTransitionException.class);
	}

	@Test
	void partialThenFullRefund() {
		Payment p = captured(1_000);

		p.refund(Money.of(400, "INR"), now);
		assertThat(p.getStatus()).isEqualTo(PaymentStatus.PARTIALLY_REFUNDED);

		p.refund(Money.of(600, "INR"), now);
		assertThat(p.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
	}

	@Test
	void cannotRefundMoreThanRemaining() {
		Payment p = captured(1_000);
		p.refund(Money.of(700, "INR"), now);

		assertThatThrownBy(() -> p.refund(Money.of(301, "INR"), now)).isInstanceOf(RefundExceedsAmountException.class);
	}

	@Test
	void cannotRefundAFailedPayment() {
		Payment p = Payment.start(UUID.randomUUID(), Money.of(1_000, "INR"), "tok_declined", null, now);
		p.fail("card_declined", now);

		assertThatThrownBy(() -> p.refund(Money.of(1, "INR"), now)).isInstanceOf(InvalidStateTransitionException.class);
	}
}