package com.paylite.ledger;

import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface LedgerEntryRepository extends Repository<LedgerEntry, UUID> {

	@Query("""
			select coalesce(sum(case when e.direction = :credit then e.amountMinor
			                         else -e.amountMinor end), 0)
			from LedgerEntry e where e.accountId = :accountId
			""")
	long signedBalance(UUID accountId, Direction credit);

	@Query("""
			select coalesce(sum(case when e.direction = :credit then e.amountMinor
			                         else -e.amountMinor end), 0)
			from LedgerEntry e
			""")
	long trialBalance(Direction credit);
}