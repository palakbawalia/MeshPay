package com.meshPay.controller;

import com.meshPay.dto.PaymentPayload;
import com.meshPay.model.Payment;
import com.meshPay.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public Payment submitPayment(@RequestParam UUID paymentId,
                                 @RequestParam UUID senderAccountId,
                                 @RequestParam UUID receiverAccountId,
                                 @RequestParam BigDecimal amount,
                                 @RequestParam(required = false) String createdAt) throws Exception {
        Instant timestamp = (createdAt != null) ? Instant.parse(createdAt) : Instant.now();
        return paymentService.submitPayment(paymentId, senderAccountId, receiverAccountId, amount, timestamp);
    }

    @GetMapping("/{id}/decrypt")
    public PaymentPayload decryptPayment(@PathVariable UUID id) throws Exception {
        Payment payment = paymentService.getById(id);
        return paymentService.decryptPayment(payment);
    }
}