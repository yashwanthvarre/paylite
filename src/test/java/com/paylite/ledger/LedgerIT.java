package com.paylite.ledger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.paylite.TestcontainersConfiguration;
import com.paylite.common.Money;
import com.paylite.merchant.MerchantService;

/**
 * Integration test: saves real receipts into a real PostgreSQL (in a throwaway container)
 * and checks the balances that come back.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LedgerIT {

	@Autowired
	LedgerService ledger;

	@Autowired
	MerchantService merchants;

	@Test
	void captureSplitsMoneyBetweenMerchantAndFees() {
		UUID merchantId = merchants.create("Riya Candles", "r-" + UUID.randomUUID() + "@ex.com").getId();
		LedgerAccount clearing = ledger.systemAccount(AccountType.CARD_CLEARING, "INR");
		LedgerAccount fees = ledger.systemAccount(AccountType.FEE_REVENUE, "INR");
		LedgerAccount riya = ledger.merchantAccount(merchantId, "INR");
		long feesBefore = ledger.balance(fees.getId());

		ledger.post("PAYMENT_CAPTURED", UUID.randomUUID(), "test capture", List.of(
			LedgerLine.debit(clearing.getId(), Money.of(50_000, "INR")),
			LedgerLine.credit(riya.getId(), Money.of(49_000, "INR")),
			LedgerLine.credit(fees.getId(), Money.of(1_000, "INR"))));

		assertThat(ledger.balance(riya.getId())).isEqualTo(49_000);
		assertThat(ledger.balance(fees.getId()) - feesBefore).isEqualTo(1_000);
		assertThat(ledger.trialBalance()).isZero();
	}

	@Test
	void sameSystemAccountIsReused() {
		UUID first = ledger.systemAccount(AccountType.FEE_REVENUE, "INR").getId();
		UUID second = ledger.systemAccount(AccountType.FEE_REVENUE, "INR").getId();

		assertThat(second).isEqualTo(first);
	}

	@Test
	void unbalancedJournalIsRefusedAndNothingIsSaved() {
		UUID merchantId = merchants.create("Sara Books", "s-" + UUID.randomUUID() + "@ex.com").getId();
		LedgerAccount clearing = ledger.systemAccount(AccountType.CARD_CLEARING, "INR");
		LedgerAccount sara = ledger.merchantAccount(merchantId, "INR");

		assertThatThrownBy(() -> ledger.post("PAYMENT_CAPTURED", UUID.randomUUID(), "broken capture", List.of(
				LedgerLine.debit(clearing.getId(), Money.of(50_000, "INR")),
				LedgerLine.credit(sara.getId(), Money.of(49_999, "INR")))))
			.isInstanceOf(UnbalancedJournalException.class);

		assertThat(ledger.balance(sara.getId())).isZero();
		assertThat(ledger.trialBalance()).isZero();
	}
}
