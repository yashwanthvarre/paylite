package com.paylite.ledger;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.paylite.common.Money;

class JournalValidatorTest {

	private final UUID a = UUID.randomUUID();
	private final UUID b = UUID.randomUUID();
	private final UUID c = UUID.randomUUID();

	@Test
	void acceptsBalancedJournal() {
		assertThatCode(() -> JournalValidator.validate(List.of(LedgerLine.debit(a, Money.of(50_000, "INR")),
				LedgerLine.credit(b, Money.of(49_000, "INR")), LedgerLine.credit(c, Money.of(1_000, "INR")))))
				.doesNotThrowAnyException();
	}

	@Test
	void rejectsUnbalancedJournal() {
		assertThatThrownBy(() -> JournalValidator.validate(
				List.of(LedgerLine.debit(a, Money.of(50_000, "INR")), LedgerLine.credit(b, Money.of(49_999, "INR")))))
				.isInstanceOf(UnbalancedJournalException.class);
	}

	@Test
	void rejectsMixedCurrencies() {
		assertThatThrownBy(() -> JournalValidator.validate(
				List.of(LedgerLine.debit(a, Money.of(100, "INR")), LedgerLine.credit(b, Money.of(100, "USD")))))
				.hasMessageContaining("one currency");
	}

	@Test
	void rejectsSingleLine() {
		assertThatThrownBy(() -> JournalValidator.validate(List.of(LedgerLine.debit(a, Money.of(100, "INR")))))
				.hasMessageContaining("at least 2");
	}
}