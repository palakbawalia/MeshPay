
package com.meshPay.model;

import jakarta.persistence.*;
        import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "settlement_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SettlementLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID paymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus resultStatus;

    // human-readable reason, e.g. "duplicate delivery detected" or "settled successfully"
    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private Instant processedAt;
}