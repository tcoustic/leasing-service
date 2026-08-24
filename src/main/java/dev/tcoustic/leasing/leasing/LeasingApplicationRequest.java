package dev.tcoustic.leasing.leasing;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record LeasingApplicationRequest(
        @NotNull Long customerId,
        @NotNull @DecimalMin("100.00") BigDecimal amount,
        @NotBlank String vehicleModel,
        @DecimalMin("0.00") BigDecimal customerIncome // Optional
) {}