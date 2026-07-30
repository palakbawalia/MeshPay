package com.meshPay.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    // generated on the sender's device, not by us -- this is what makes
    // idempotency possible later since the same payment always carries the same id
    @Id
    private UUID id;

    // the three pieces needed to decrypt -- see EncryptedEnvelope for what each holds
    @Column(nullable = false, columnDefinition = "TEXT")
    private String encryptedAesKey;

    @Column(nullable = false)
    private String iv;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String ciphertext;

    // set on the sender's device at creation, used for staleness checks in Step 6.
    // kept in the clear since we need to check this before decrypting anything.
    @Column(nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
}