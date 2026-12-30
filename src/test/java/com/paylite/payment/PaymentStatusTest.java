package com.paylite.payment;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PaymentStatusTest {

	@Test
	void allowsTheHappyPath() {
		assertThat(PaymentStatus.PROCESSING.canMoveTo(PaymentStatus.AUTHORIZED)).isTrue();
		assertThat(PaymentStatus.AUTHORIZED.canMoveTo(PaymentStatus.CAPTURED)).isTrue();
		assertThat(PaymentStatus.CAPTURED.canMoveTo(PaymentStatus.REFUNDED)).isTrue();
	}

	@Test
	void neverGoesBackwards() {
		assertThat(PaymentStatus.CAPTURED.canMoveTo(PaymentStatus.AUTHORIZED)).isFalse();
		assertThat(PaymentStatus.FAILED.canMoveTo(PaymentStatus.CAPTURED)).isFalse();
	}

	@Test
	void finalStatusesAreFinal() {
		assertThat(PaymentStatus.REFUNDED.isFinal()).isTrue();
		assertThat(PaymentStatus.CANCELED.isFinal()).isTrue();
		assertThat(PaymentStatus.CAPTURED.isFinal()).isFalse();
	}
}