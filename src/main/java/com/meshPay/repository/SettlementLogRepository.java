
package com.meshPay.repository;

import com.meshPay.model.SettlementLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SettlementLogRepository extends JpaRepository<SettlementLog, UUID> {
}