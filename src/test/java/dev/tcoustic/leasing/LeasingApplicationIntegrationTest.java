package dev.tcoustic.leasing;

import dev.tcoustic.leasing.customer.Customer;
import dev.tcoustic.leasing.customer.CustomerRepository;
import dev.tcoustic.leasing.leasing.LeasingApplicationRequest;
import dev.tcoustic.leasing.leasing.LeasingApplicationStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class LeasingApplicationIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    @DisplayName("Precedence 1: Application income overrides customer profile income")
    void applicationIncomePrecedence() throws Exception {
        // Customer profile has low income (1,000), which would normally REJECT a 20,000 loan
        Customer customer = createCustomer("Alice", "alice@example.com", new BigDecimal("1000.00"));

        // Application includes higher income (10,000) -> 20,000 / 10,000 = ratio 2.0 (APPROVED)
        LeasingApplicationRequest request = LeasingApplicationRequest.builder()
                .customerId(customer.getId())
                .amount(new BigDecimal("20000.00"))
                .vehicleModel("Toyota Corolla")
                .customerIncome(new BigDecimal("10000.00"))
                .build();

        Long appId = createApplication(request);
        assertDecisionResult(appId, LeasingApplicationStatus.APPROVED);
    }

    @Test
    @DisplayName("Precedence 2: Customer profile income used when application income is omitted")
    void customerIncomeFallbackPrecedence() throws Exception {
        // Customer profile income is 5,000
        Customer customer = createCustomer("Bob", "bob@example.com", new BigDecimal("5000.00"));

        // Application has NO income -> Falls back to 5,000 profile income.
        // 20,000 / 5,000 = ratio 4.0 (MANUAL_REVIEW)
        LeasingApplicationRequest request = LeasingApplicationRequest.builder()
                .customerId(customer.getId())
                .amount(new BigDecimal("20000.00"))
                .vehicleModel("Toyota Corolla")
                .build();

        Long appId = createApplication(request);
        assertDecisionResult(appId, LeasingApplicationStatus.MANUAL_REVIEW);
    }

    @Test
    @DisplayName("Precedence 3: Static limits used when neither application nor customer has income")
    void staticThresholdFallbackPrecedence() throws Exception {
        // Customer profile has NO income
        Customer customer = createCustomer("Charlie", "charlie@example.com", null);

        // Application has NO income -> Static fallback used (5,000 <= 10,000 autoApproveLimit -> APPROVED)
        LeasingApplicationRequest request = LeasingApplicationRequest.builder()
                .customerId(customer.getId())
                .amount(new BigDecimal("5000.00"))
                .vehicleModel("Toyota Corolla")
                .build();

        Long appId = createApplication(request);
        assertDecisionResult(appId, LeasingApplicationStatus.APPROVED);
    }

    // Helper methods for clean test setup
    private Customer createCustomer(String name, String email, BigDecimal income) {
        Customer customer = Customer.builder()
                .firstName(name)
                .lastName("Test")
                .email(email)
                .income(income)
                .build();
        return customerRepository.save(customer);
    }

    private Long createApplication(LeasingApplicationRequest request) throws Exception {
        String response = mockMvc.perform(post("/api/leasing-applications")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("EMPLOYEE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    private void assertDecisionResult(Long applicationId, LeasingApplicationStatus expectedStatus) throws Exception {
        mockMvc.perform(post("/api/leasing-applications/{id}/decision", applicationId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("EMPLOYEE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(expectedStatus.name()));
    }
}