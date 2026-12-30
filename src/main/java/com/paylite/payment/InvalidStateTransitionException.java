package com.paylite.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidStateTransitionException extends RuntimeException {

	public InvalidStateTransitionException(PaymentStatus from, PaymentStatus to) {
		super("cannot move a payment from" + from + " to " + to);
	}
}
