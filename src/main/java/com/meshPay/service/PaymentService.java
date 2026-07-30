
package com.meshPay.service;
import com.meshPay.exception.PaymentNotFoundException;
import tools.jackson.databind.ObjectMapper;
import com.meshPay.crypto.EncryptedEnvelope;
import com.meshPay.crypto.HybridCryptoService;
import com.meshPay.dto.PaymentPayload;
import com.meshPay.model.Payment;
import com.meshPay.model.PaymentStatus;
import com.meshPay.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final HybridCryptoService cryptoService;
    private final ObjectMapper objectMapper;

    public PaymentService(PaymentRepository paymentRepository,
                          HybridCryptoService cryptoService,
                          ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.cryptoService = cryptoService;
        this.objectMapper = objectMapper;
    }
    public Payment getById(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    // Called on the "sender" side, simulating what happens before a payment
    // ever leaves the originating device -- encrypt now, store the encrypted form.
    public Payment createEncryptedPayment(UUID senderAccountId, UUID receiverAccountId, java.math.BigDecimal amount) throws Exception {
        PaymentPayload payload = new PaymentPayload(senderAccountId, receiverAccountId, amount);
        String payloadJson = objectMapper.writeValueAsString(payload);

        EncryptedEnvelope envelope = cryptoService.encrypt(payloadJson);

        Payment payment = new Payment();
        payment.setId(UUID.randomUUID());
        payment.setEncryptedAesKey(envelope.getEncryptedAesKey());
        payment.setIv(envelope.getIv());
        payment.setCiphertext(envelope.getCiphertext());
        payment.setCreatedAt(Instant.now());
        payment.setStatus(PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }

    // Called on the backend side once a payment reaches us -- decrypt to
    // recover the actual sender/receiver/amount for settlement processing.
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