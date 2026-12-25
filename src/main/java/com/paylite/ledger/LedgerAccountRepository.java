package com.paylite.ledger;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, UUID> {

	Optional<LedgerAccount> findByTypeAndMerchantIdAndCurrency(AccountType type, UUID merchantId, String curreny);

	Optional<LedgerAccount> findByTypeAndMerchantIdIsNullAndCurrency(AccountType type, String curreny);

}
