package com.meshPay.model;

public enum PaymentStatus {
    PENDING,
    SETTLED,
    REJECTED_DUPLICATE,
    REJECTED_STALE,
    REJECTED_TAMPERED,
    REJECTED_INSUFFICIENT_BALANCE
}