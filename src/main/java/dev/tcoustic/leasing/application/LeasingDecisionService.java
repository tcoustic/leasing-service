package dev.tcoustic.leasing.application;

import dev.tcoustic.leasing.leasing.LeasingApplicationStatus;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class LeasingDecisionService {

    private static final BigDecimal AUTO_APPROVE_LIMIT = new BigDecimal("10000");
    private static final BigDecimal AUTO_REJECT_LIMIT = new BigDecimal("100000");

    public LeasingApplicationStatus evaluate(BigDecimal amount) {
        if (amount.compareTo(AUTO_APPROVE_LIMIT) <= 0) {
            return LeasingApplicationStatus.APPROVED;
        }
        if (amount.compareTo(AUTO_REJECT_LIMIT) >= 0) {
            return LeasingApplicationStatus.REJECTED;
        }
        return LeasingApplicationStatus.MANUAL_REVIEW;
    }
}