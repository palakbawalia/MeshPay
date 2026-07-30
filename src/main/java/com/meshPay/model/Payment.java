
package com.meshPay.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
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

    @Column(nullable = false)
    private UUID senderAccountId;

    @Column(nullable = false)
    private UUID receiverAccountId;

    @Column(nullable = false)
    private BigDecimal amount;

    // set on the sender's device at creation, used for staleness checks in Step 6
    @Column(nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
}