package dev.tcoustic.leasing.leasing;

import dev.tcoustic.leasing.customer.Customer;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "leasing_application")
public class LeasingApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "customer_income")
    private BigDecimal customerIncome;

    @Column(name = "vehicle_model", nullable = false)
    private String vehicleModel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeasingApplicationStatus status = LeasingApplicationStatus.NEW;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LeasingApplication() {}

    public LeasingApplication(Customer customer, BigDecimal amount, String vehicleModel) {
        this.customer = customer;
        this.amount = amount;
        this.vehicleModel = vehicleModel;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getCustomerIncome() { return customerIncome; }
    public void setCustomerIncome(BigDecimal customerIncome) { this.customerIncome = customerIncome; }
    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
    public LeasingApplicationStatus getStatus() { return status; }
    public void setStatus(LeasingApplicationStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}