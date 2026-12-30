package com.paylite.payment;

import java.util.Map;
import java.util.Set;

public enum PaymentStatus {

	PROCESSING, AUTHORIZED, FAILED, CANCELED, CAPTURED, PARTIALLY_REFUNDED, REFUNDED;

	private static final Map<PaymentStatus, Set<PaymentStatus>> ALLOWED = Map.of(PROCESSING, Set.of(AUTHORIZED, FAILED),
			AUTHORIZED, Set.of(CAPTURED, CANCELED), CAPTURED, Set.of(PARTIALLY_REFUNDED, REFUNDED), PARTIALLY_REFUNDED,
			Set.of(PARTIALLY_REFUNDED, REFUNDED), FAILED, Set.of(), CANCELED, Set.of(), REFUNDED, Set.of());

	public boolean canMoveTo(PaymentStatus next) {
		return ALLOWED.get(this).contains(next);
	}

	public boolean isFinal() {
		return ALLOWED.get(this).isEmpty();
	}
}
