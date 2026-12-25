package com.paylite.ledger;

import java.util.UUID;

import com.paylite.common.Money;

public record LedgerLine(UUID accountId, Direction direction, Money amount) {

	public static LedgerLine debit(UUID accountId, Money amount) {
		return new LedgerLine(accountId, Direction.DEBIT, amount);
	}

	public static LedgerLine credit(UUID accountId, Money amount) {
		return new LedgerLine(accountId, Direction.CREDIT, amount);
	}
}
