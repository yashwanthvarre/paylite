package com.paylite.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MoneyTest {

	@Test
	void doublesAreNotSafeForMoney() {
		assertThat(0.1 + 0.2).isNotEqualTo(0.3);
	}

	@Test
	void addsAmountsInTheSameCurrency() {
		Money total = Money.of(50_000, "INR").plus(Money.of(2_550, "INR"));
		assertThat(total).isEqualTo(Money.of(52_550, "INR"));
	}

	@Test
	void refusesNegativeAmounts() {
		assertThatThrownBy(() -> Money.of(-1, "INR")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void refusesUnknownCurrency() {
		assertThatThrownBy(() -> Money.of(100, "ABC")).hasMessageContaining("unknown currency");
	}

	@Test
	void refusesMixingCurrencies() {
		assertThatThrownBy(() -> Money.of(100, "INR").plus(Money.of(100, "USD"))).hasMessageContaining("cannot mix");
	}

	@Test
	void refusesSubtractingMoreThanAvailable() {
		assertThatThrownBy(() -> Money.of(100, "INR").minus(Money.of(101, "INR")))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void feeRoundsHalfUp() {
		assertThat(Money.of(1_025, "INR").percentage(200)).isEqualTo(Money.of(21, "INR"));
	}

	@Test
	void showsDecimalsOnlyForDisplay() {
		assertThat(Money.of(50_000, "INR").toDisplayString()).isEqualTo("500.00 INR");
		assertThat(Money.of(500, "JPY").toDisplayString()).isEqualTo("500 JPY");
	}

}