
package com.meshPay.integration;

import com.meshPay.dto.CreateAccountRequest;
import com.meshPay.model.Account;
import com.meshPay.model.Payment;
import com.meshPay.model.PaymentStatus;
import com.meshPay.repository.AccountRepository;
import com.meshPay.repository.PaymentRepository;
import com.meshPay.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    private Account sender;
    private Account receiver;

    // runs before EVERY test method -- gives each test a clean pair of
    // accounts with known starting balances, so tests don't interfere
    // with each other or depend on execution order
    @BeforeEach
    void setUp() {
        sender = new Account();
        sender.setOwnerName("test-sender-" + UUID.randomUUID());
        sender.setBalance(new BigDecimal("1000.00"));
        sender = accountRepository.save(sender);

        receiver = new Account();
        receiver.setOwnerName("test-receiver-" + UUID.randomUUID());
        receiver.setBalance(new BigDecimal("500.00"));
        receiver = accountRepository.save(receiver);
    }

    @Test
    void settlesValidPaymentAndUpdatesBalancesCorrectly() throws Exception {
        UUID paymentId = UUID.randomUUID();

        Payment result = paymentService.submitPayment(
                paymentId, sender.getId(), receiver.getId(),
                new BigDecimal("200.00"), Instant.now());

        assertEquals(PaymentStatus.SETTLED, result.getStatus());

        Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();
        Account updatedReceiver = accountRepository.findById(receiver.getId()).orElseThrow();

        assertEquals(new BigDecimal("800.00"), updatedSender.getBalance());
        assertEquals(new BigDecimal("700.00"), updatedReceiver.getBalance());
    }

    @Test
    void rejectsDuplicatePaymentSubmission() throws Exception {
        UUID paymentId = UUID.randomUUID();
        Instant now = Instant.now();

        // first submission -- should settle normally
        Payment first = paymentService.submitPayment(
                paymentId, sender.getId(), receiver.getId(), new BigDecimal("100.00"), now);
        assertEquals(PaymentStatus.SETTLED, first.getStatus());

        // second submission, SAME payment id -- simulates a duplicate mesh delivery
        Payment second = paymentService.submitPayment(
                paymentId, sender.getId(), receiver.getId(), new BigDecimal("100.00"), now);
        assertEquals(PaymentStatus.REJECTED_DUPLICATE, second.getStatus());

        // critically: sender should only be debited ONCE, not twice
        Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();
        assertEquals(new BigDecimal("900.00"), updatedSender.getBalance());
    }

    @Test
    void rejectsStalePayment() throws Exception {
        UUID paymentId = UUID.randomUUID();
        Instant staleTimestamp = Instant.now().minusSeconds(48 * 3600); // 48 hours ago

        Payment result = paymentService.submitPayment(
                paymentId, sender.getId(), receiver.getId(),
                new BigDecimal("100.00"), staleTimestamp);

        assertEquals(PaymentStatus.REJECTED_STALE, result.getStatus());

        // balances must be untouched -- the payment never should have
        // reached settlement logic at all
        Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();
        assertEquals(new BigDecimal("1000.00"), updatedSender.getBalance());
    }

    @Test
    void rejectsPaymentExceedingSenderBalance() {
        UUID paymentId = UUID.randomUUID();

        Exception exception = assertThrows(Exception.class, () ->
                paymentService.submitPayment(
                        paymentId, sender.getId(), receiver.getId(),
                        new BigDecimal("999999.00"), Instant.now())
        );

        assertTrue(exception.getMessage().contains("Insufficient balance"));

        // sender's balance must remain exactly what it started as --
        // proves the failed settlement rolled back cleanly
        Account updatedSender = accountRepository.findById(sender.getId()).orElseThrow();
        assertEquals(new BigDecimal("1000.00"), updatedSender.getBalance());
    }
}