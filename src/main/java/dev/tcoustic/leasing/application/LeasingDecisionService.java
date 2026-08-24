package dev.tcoustic.leasing.application;

import dev.tcoustic.leasing.leasing.LeasingApplicationStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class LeasingDecisionService {

    private final LeasingProperties properties;

    public LeasingDecisionService(LeasingProperties properties) {
        this.properties = properties;
    }

    public LeasingApplicationStatus evaluate(BigDecimal amount, BigDecimal effectiveIncome) {
        if (effectiveIncome != null && effectiveIncome.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal ratio = amount.divide(effectiveIncome, 2, RoundingMode.HALF_UP);

            if (ratio.compareTo(properties.approveRatio()) <= 0) {
                return LeasingApplicationStatus.APPROVED;
            }
            if (ratio.compareTo(properties.rejectRatio()) >= 0) {
                return LeasingApplicationStatus.REJECTED;
            }
            return LeasingApplicationStatus.MANUAL_REVIEW;
        }

        if (amount.compareTo(properties.autoApproveLimit()) <= 0) {
            return LeasingApplicationStatus.APPROVED;
        }
        if (amount.compareTo(properties.autoRejectLimit()) >= 0) {
            return LeasingApplicationStatus.REJECTED;
        }
        return LeasingApplicationStatus.MANUAL_REVIEW;
    }
}