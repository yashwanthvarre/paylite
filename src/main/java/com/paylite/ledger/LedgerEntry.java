package com.paylite.ledger;

import java.time.Instant;
import java.util.UUID;

import com.paylite.common.Money;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "ledger_entries")
public class LedgerEntry {
	@Id
	private UUID id;

	@Column(name = "account_id", nullable = false)
	private UUID accountId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "journal_entry_id")
	private JournalEntry journalEntry;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Direction direction;

	@Column(name = "amount_minor", nullable = false)
	private long amountMinor;

	@Column(nullable = false)
	private String currency;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected LedgerEntry() {
	}

	LedgerEntry(JournalEntry journal, UUID accountId, Direction direction, Money amount, Instant now) {
		this.id = UUID.randomUUID();
		this.journalEntry = journal;
		this.accountId = accountId;
		this.direction = direction;
		this.amountMinor = amount.amountMinor();
		this.currency = amount.currency();
		this.createdAt = now;
	}

	public UUID getAccountId() {
		return accountId;
	}

	public Direction getDirection() {
		return direction;
	}

	public Money getMoney() {
		return Money.of(amountMinor, currency);
	}

}
