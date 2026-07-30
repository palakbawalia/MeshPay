
package com.meshPay.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class AccountResponse {
    private UUID id;
    private String ownerName;
    private BigDecimal balance;
}