package com.meshPay.service;

import org.springframework.web.bind.annotation.RequestParam;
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
    private final StalenessValidator stalenessValidator;

    public PaymentService(PaymentRepository paymentRepository,
                          HybridCryptoService cryptoService,
                          ObjectMapper objectMapper,
                          IdempotencyService idempotencyService,
                          SettlementService settlementService,
                          StalenessValidator stalenessValidator) {
        this.paymentRepository = paymentRepository;
        this.cryptoService = cryptoService;
        this.objectMapper = objectMapper;
        this.idempotencyService = idempotencyService;
        this.settlementService = settlementService;
        this.stalenessValidator = stalenessValidator;
    }

    public Payment submitPayment(UUID paymentId, UUID senderAccountId, UUID receiverAccountId,
                                 BigDecimal amount, Instant createdAt) throws Exception {

        if (idempotencyService.isDuplicate(paymentId)) {
            return buildRejectedDuplicate(paymentId, createdAt);
        }

        if (stalenessValidator.isStale(createdAt)) {
            return buildRejectedStale(paymentId, createdAt);
        }

        PaymentPayload payload = new PaymentPayload(senderAccountId, receiverAccountId, amount);
        String payloadJson = objectMapper.writeValueAsString(payload);
        EncryptedEnvelope envelope = cryptoService.encrypt(payloadJson);

        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setEncryptedAesKey(envelope.getEncryptedAesKey());
        payment.setIv(envelope.getIv());
        payment.setCiphertext(envelope.getCiphertext());
        payment.setCreatedAt(createdAt);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        settlementService.settle(payment, payload);

        return paymentRepository.findById(paymentId).orElseThrow();
    }

    private Payment buildRejectedStale(UUID paymentId, Instant createdAt) {
        Payment rejected = new Payment();
        rejected.setId(paymentId);
        rejected.setStatus(PaymentStatus.REJECTED_STALE);
        rejected.setCreatedAt(createdAt);
        return rejected;
    }

    private Payment buildRejectedDuplicate(UUID paymentId, Instant createdAt) {
        Payment rejected = new Payment();
        rejected.setId(paymentId);
        rejected.setStatus(PaymentStatus.REJECTED_DUPLICATE);
        rejected.setCreatedAt(createdAt);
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