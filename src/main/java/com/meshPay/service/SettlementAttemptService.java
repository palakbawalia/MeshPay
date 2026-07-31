
package com.meshPay.service;

import com.meshPay.dto.PaymentPayload;
import com.meshPay.exception.InsufficientBalanceException;
import com.meshPay.model.*;
        import com.meshPay.repository.AccountRepository;
import com.meshPay.repository.PaymentRepository;
import com.meshPay.repository.SettlementLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SettlementAttemptService {

    private final AccountRepository accountRepository;
    private final PaymentRepository paymentRepository;
    private final SettlementLogRepository settlementLogRepository;

    public SettlementAttemptService(AccountRepository accountRepository,
                                    PaymentRepository paymentRepository,
                                    SettlementLogRepository settlementLogRepository) {
        this.accountRepository = accountRepository;
        this.paymentRepository = paymentRepository;
        this.settlementLogRepository = settlementLogRepository;
    }

    @Transactional
    public void attempt(Payment payment, PaymentPayload payload) {
        Account sender = accountRepository.findById(payload.getSenderAccountId())
                .orElseThrow(() -> new RuntimeException("Sender account not found"));
        Account receiver = accountRepository.findById(payload.getReceiverAccountId())
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        if (sender.getBalance().compareTo(payload.getAmount()) < 0) {
            payment.setStatus(PaymentStatus.REJECTED_INSUFFICIENT_BALANCE);
            paymentRepository.save(payment);
            throw new InsufficientBalanceException(sender.getId());
        }

        sender.setBalance(sender.getBalance().subtract(payload.getAmount()));
        receiver.setBalance(receiver.getBalance().add(payload.getAmount()));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        payment.setStatus(PaymentStatus.SETTLED);
        paymentRepository.save(payment);

        logSettlement(payment.getId(), PaymentStatus.SETTLED, "Settled successfully");
    }

    void logSettlement(UUID paymentId, PaymentStatus status, String reason) {
        SettlementLog log = new SettlementLog();

        log.setPaymentId(paymentId);
        log.setResultStatus(status);
        log.setReason(reason);
        log.setProcessedAt(Instant.now());
        settlementLogRepository.save(log);
    }
}