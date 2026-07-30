
package com.meshPay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateAccountRequest {

    @NotBlank(message = "ownerName is required")
    private String ownerName;

    @NotNull(message = "initial balance is required")
    @DecimalMin(value = "0.0", message = "initial balance cannot be negative")
    private BigDecimal initialBalance;
}