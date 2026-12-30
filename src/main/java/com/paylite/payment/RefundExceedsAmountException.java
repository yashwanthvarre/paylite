package com.paylite.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.paylite.common.Money;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class RefundExceedsAmountException extends RuntimeException {
	public RefundExceedsAmountException(Money requested, Money remaining) {
		super("refund of " + requested.toDisplayString() + " is more than the remaining "
				+ remaining.toDisplayString());
	}
}
