package com.paylite.ledger;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerService {

	private final LedgerAccountRepository accounts;
	private final JournalEntryRepository journals;
	private final LedgerEntryRepository entries;
	private final Clock clock;

	public LedgerService(LedgerAccountRepository accounts, JournalEntryRepository journals,
			LedgerEntryRepository entries, Clock clock) {
		this.accounts = accounts;
		this.journals = journals;
		this.entries = entries;
		this.clock = clock;
	}

	@Transactional
	public LedgerAccount systemAccount(AccountType type, String currency) {
		return accounts.findByTypeAndMerchantIdIsNullAndCurrency(type, currency)
				.orElseGet(() -> accounts.save(new LedgerAccount(type, null, currency, Instant.now(clock))));
	}

	@Transactional
	public LedgerAccount merchantAccount(UUID merchantId, String currency) {
		UUID merchanId;
		return accounts.findByTypeAndMerchantIdAndCurrency(AccountType.MERCHANT_BALANCE, merchantId, currency)
				.orElseGet(() -> accounts.save(
						new LedgerAccount(AccountType.MERCHANT_BALANCE, merchantId, currency, Instant.now(clock))));

	}

	public JournalEntry post(String type, UUID referenceId, String description, List<LedgerLine> lines) {
		JournalValidator.validate(lines);
		JournalEntry journal = new JournalEntry(type, referenceId, description, Instant.now(clock));
		lines.forEach(l -> journal.addLine(l.accountId(), l.direction(), l.amount()));
		return journals.save(journal);
	}

	@Transactional(readOnly = true)
	public long balance(UUID accountId) {
		return entries.signedBalance(accountId, Direction.CREDIT);
	}

	@Transactional(readOnly = true)
	public long trialBalance() {
		return entries.trialBalance(Direction.CREDIT);
	}

}
