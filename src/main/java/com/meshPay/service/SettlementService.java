package com.meshPay.service;

import com.meshPay.dto.PaymentPayload;
import com.meshPay.model.Payment;
import com.meshPay.model.PaymentStatus;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
public class SettlementService {

    private static final int MAX_RETRIES = 3;

    private final SettlementAttemptService settlementAttemptService;

    public SettlementService(SettlementAttemptService settlementAttemptService) {
        this.settlementAttemptService = settlementAttemptService;
    }

    public void settle(Payment payment, PaymentPayload payload) {
        int attempts = 0;
        while (true) {
            try {
                settlementAttemptService.attempt(payment, payload);
                return;
            } catch (OptimisticLockingFailureException e) {
                attempts++;
                if (attempts >= MAX_RETRIES) {
                    settlementAttemptService.logSettlement(payment.getId(), PaymentStatus.REJECTED_STALE,
                            "Settlement failed after " + MAX_RETRIES + " retries due to concurrent updates");
                    throw e;
                }
                sleepBriefly();
            }
        }
    }

    private void sleepBriefly() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}