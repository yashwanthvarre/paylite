package com.paylite.common;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record Money(long amountMinor, String currency) {
	public Money {
		Objects.requireNonNull(currency, "currency is required");
		if (amountMinor < 0) {
			throw new IllegalArgumentException("amount cannot be negative");
		}
		try {
			Currency.getInstance(currency);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("unknown currency:" + currency);
		}
	}

	public static Money of(long amountMinor, String currency) {
		return new Money(amountMinor, currency);
	}

	public Money plus(Money other) {
		requireSameCurrency(other);
		return new Money(Math.addExact(amountMinor, other.amountMinor), currency);
	}

	public boolean isGreaterThan(Money other) {
		requireSameCurrency(other);
		return amountMinor > other.amountMinor;
	}

	public Money percentage(int basisPoints) {
		long scaled = Math.multiplyExact(amountMinor, (long) basisPoints);
		return new Money((scaled + 5_000) / 10_000, currency);
	}

	public String toDisplayString() {
		int digits = Currency.getInstance(currency).getDefaultFractionDigits();
		return BigDecimal.valueOf(amountMinor, digits).toPlainString() + " " + currency;
	}

	private void requireSameCurrency(Money other) {
		if (!currency.equals(other.currency)) {
			throw new IllegalArgumentException("cannot mix " + currency + " and" + other.currency);
		}
	}

	public Money minus(Money other) {
		requireSameCurrency(other);
		return new Money(Math.subtractExact(amountMinor, other.amountMinor), currency);
	}
}
