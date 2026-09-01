package dev.tcoustic.leasing.application;

import dev.tcoustic.leasing.customer.Customer;
import dev.tcoustic.leasing.customer.CustomerService;
import dev.tcoustic.leasing.leasing.LeasingApplication;
import dev.tcoustic.leasing.leasing.LeasingApplicationRepository;
import dev.tcoustic.leasing.leasing.LeasingApplicationRequest;
import dev.tcoustic.leasing.leasing.LeasingApplicationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class LeasingApplicationService {

    private final LeasingApplicationRepository repository;
    private final CustomerService customerService;
    private final LeasingDecisionService decisionService;

    public LeasingApplicationService(LeasingApplicationRepository repository,
                                     CustomerService customerService,
                                     LeasingDecisionService decisionService) {
        this.repository = repository;
        this.customerService = customerService;
        this.decisionService = decisionService;
    }

    @Transactional
    public LeasingApplication createApplication(LeasingApplicationRequest request) {
        Customer customer = customerService.getCustomer(request.customerId());

        LeasingApplication app = LeasingApplication.builder()
                .customer(customer)
                .amount(request.amount())
                .vehicleModel(request.vehicleModel())
                .customerIncome(request.customerIncome())
                .status(LeasingApplicationStatus.NEW)
                .build();

        return repository.save(app);
    }

    public LeasingApplication getApplication(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
    }

    public List<LeasingApplication> getApplicationsByStatus(LeasingApplicationStatus status) {
        return repository.findByStatus(status);
    }

    @Transactional
    public LeasingApplication processDecision(Long id) {
        LeasingApplication app = getApplication(id);

        if (app.getStatus() != LeasingApplicationStatus.NEW) {
            throw new IllegalStateException("Only NEW applications can be processed");
        }

        BigDecimal effectiveIncome = Optional.ofNullable(app.getCustomerIncome())
                .orElseGet(() -> Optional.ofNullable(app.getCustomer())
                        .map(Customer::getIncome)
                        .orElse(null));

        LeasingApplicationStatus decision = decisionService.evaluate(app.getAmount(), effectiveIncome);
        app.setStatus(decision);

        return repository.save(app);
    }
}