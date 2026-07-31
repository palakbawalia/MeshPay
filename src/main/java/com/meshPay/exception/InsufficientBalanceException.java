
package com.meshPay.exception;

import java.util.UUID;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(UUID accountId) {
        super("Insufficient balance in account: " + accountId);
    }
}