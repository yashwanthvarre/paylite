package com.paylite.bank;

import com.paylite.common.Money;

public interface BankClient {
	BankResponse authorize(String cardToken, Money amount);
}
