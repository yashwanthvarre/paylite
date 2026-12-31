package com.paylite.bank;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.paylite.common.Money;

@Component
public class SimulatedBankClient implements BankClient {

	@Override
	public BankResponse authorize(String cardToken, Money amount) {
		return switch (cardToken) {
		case "tok_visa_success", "tok_mastercard_success" -> BankResponse.approved("bank_" + UUID.randomUUID());
		case "tok_declined" -> BankResponse.declined("card_declined");
		case "tok_insufficient_funds" -> BankResponse.declined("insufficient_funds");
		default -> BankResponse.declined("invalid_card_token");
		};
	}
}