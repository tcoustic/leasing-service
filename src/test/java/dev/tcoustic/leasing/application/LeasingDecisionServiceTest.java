package dev.tcoustic.leasing.application;

import dev.tcoustic.leasing.leasing.LeasingApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LeasingDecisionServiceTest {

    private LeasingDecisionService decisionService;

    @BeforeEach
    void setUp() {
        LeasingProperties properties = new LeasingProperties(
                new BigDecimal("10000.00"), // autoApproveLimit
                new BigDecimal("100000.00"), // autoRejectLimit
                new BigDecimal("3.0"),      // approveRatio
                new BigDecimal("6.0")       // rejectRatio
        );
        decisionService = new LeasingDecisionService(properties);
    }

    @ParameterizedTest(name = "Amount: {0}, Income: {1} -> Status: {2}")
    @CsvSource({
            "3000.00,  1000.00, APPROVED",       // Ratio 3.0 (<= 3.0)
            "4500.00,  1000.00, MANUAL_REVIEW",  // Ratio 4.5 (between 3.0 and 6.0)
            "6000.00,  1000.00, REJECTED",       // Ratio 6.0 (>= 6.0)
            "10000.00, 1000.00, REJECTED"        // Ratio 10.0 (>= 6.0)
    })
    @DisplayName("Evaluate application using dynamic debt-to-income ratio")
    void evaluateWithEffectiveIncome(BigDecimal amount, BigDecimal income, LeasingApplicationStatus expectedStatus) {
        LeasingApplicationStatus status = decisionService.evaluate(amount, income);
        assertThat(status).isEqualTo(expectedStatus);
    }

    @ParameterizedTest(name = "Static limit fallback: Amount {0} -> Status {1}")
    @CsvSource({
            "10000.00,  APPROVED",
            "50000.00,  MANUAL_REVIEW",
            "100000.00, REJECTED"
    })
    @DisplayName("Fallback to static limits when income is null")
    void evaluateStaticFallback(BigDecimal amount, LeasingApplicationStatus expectedStatus) {
        assertThat(decisionService.evaluate(amount, null)).isEqualTo(expectedStatus);
    }
}