package com.meshPay.service;

import tools.jackson.databind.ObjectMapper;
import com.meshPay.crypto.EncryptedEnvelope;
import com.meshPay.crypto.HybridCryptoService;
import com.meshPay.dto.PaymentPayload;
import com.meshPay.exception.PaymentNotFoundException;
import com.meshPay.model.Payment;
import com.meshPay.model.PaymentStatus;
import com.meshPay.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final HybridCryptoService cryptoService;
    private final ObjectMapper objectMapper;
    private final IdempotencyService idempotencyService;
    private final SettlementService settlementService;

    public PaymentService(PaymentRepository paymentRepository,
                          HybridCryptoService cryptoService,
                          ObjectMapper objectMapper,
                          IdempotencyService idempotencyService,
                          SettlementService settlementService) {
        this.paymentRepository = paymentRepository;
        this.cryptoService = cryptoService;
        this.objectMapper = objectMapper;
        this.idempotencyService = idempotencyService;
        this.settlementService = settlementService;
    }

    // Simulates a bridge device uploading a payment to the backend.
    // paymentId is supplied by the caller (the original sender device) so the
    // SAME id travels with every resubmission -- that's what makes dedup possible.
    public Payment submitPayment(UUID paymentId, UUID senderAccountId, UUID receiverAccountId, BigDecimal amount) throws Exception {
        if (idempotencyService.isDuplicate(paymentId)) {
            return buildRejectedDuplicate(paymentId);
        }

        PaymentPayload payload = new PaymentPayload(senderAccountId, receiverAccountId, amount);
        String payloadJson = objectMapper.writeValueAsString(payload);
        EncryptedEnvelope envelope = cryptoService.encrypt(payloadJson);

        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setEncryptedAesKey(envelope.getEncryptedAesKey());
        payment.setIv(envelope.getIv());
        payment.setCiphertext(envelope.getCiphertext());
        payment.setCreatedAt(Instant.now());
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        settlementService.settle(payment, payload);

        return paymentRepository.findById(paymentId).orElseThrow();
    }

    // Builds an in-memory (not persisted) representation of a rejected duplicate --
    // we don't need a full DB round-trip just to tell the caller "already processed"
    private Payment buildRejectedDuplicate(UUID paymentId) {
        Payment rejected = new Payment();
        rejected.setId(paymentId);
        rejected.setStatus(PaymentStatus.REJECTED_DUPLICATE);
        rejected.setCreatedAt(Instant.now());
        return rejected;
    }

    public Payment getById(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    public PaymentPayload decryptPayment(Payment payment) throws Exception {
        EncryptedEnvelope envelope = new EncryptedEnvelope(
                payment.getEncryptedAesKey(),
                payment.getIv(),
                payment.getCiphertext()
        );
        String payloadJson = cryptoService.decrypt(envelope);
        return objectMapper.readValue(payloadJson, PaymentPayload.class);
    }
}