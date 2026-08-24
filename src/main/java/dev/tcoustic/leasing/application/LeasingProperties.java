package dev.tcoustic.leasing.application;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.math.BigDecimal;

@ConfigurationProperties(prefix = "leasing.decision")
public record LeasingProperties(
        BigDecimal autoApproveLimit,
        BigDecimal autoRejectLimit,
        BigDecimal approveRatio,
        BigDecimal rejectRatio
) {}