package com.paylite.ledger;

import java.util.List;

final class JournalValidator {

	private JournalValidator() {
	}

	static void validate(List<LedgerLine> lines) {
		if (lines == null || lines.size() < 2) {
			throw new UnbalancedJournalException("a journal needs at least 2 lines");
		}

		String currency = lines.get(0).amount().currency();
		long debits = 0;
		long credits = 0;

		for (LedgerLine line : lines) {
			if (!line.amount().currency().equals(currency)) {
				throw new UnbalancedJournalException("all lines must use one currency");
			}
			if (line.amount().amountMinor() == 0) {
				throw new UnbalancedJournalException("a line cannot be zero");
			}
			if (line.direction() == Direction.DEBIT) {
				debits = Math.addExact(debits, line.amount().amountMinor());
			} else {
				credits = Math.addExact(credits, line.amount().amountMinor());
			}
		}

		if (debits != credits) {
			throw new UnbalancedJournalException("debits (" + debits + ") must equal credits (" + credits + ")");
		}
	}
}