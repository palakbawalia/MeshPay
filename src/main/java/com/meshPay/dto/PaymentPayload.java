
package com.meshPay.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

// This is the actual sensitive payment data -- it only ever exists in plaintext
// briefly, in memory, before being encrypted (sender side) or after being
// decrypted (server side). Never persisted to disk in this form.
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentPayload {
    private UUID senderAccountId;
    private UUID receiverAccountId;
    private BigDecimal amount;
}