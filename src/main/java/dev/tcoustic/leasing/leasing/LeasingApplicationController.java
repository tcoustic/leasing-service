package dev.tcoustic.leasing.leasing;

import dev.tcoustic.leasing.application.LeasingApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leasing-applications")
public class LeasingApplicationController {

    private final LeasingApplicationService applicationService;

    public LeasingApplicationController(LeasingApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeasingApplication createApplication(@RequestBody @Valid LeasingApplicationRequest request) {
        return applicationService.createApplication(request);
    }

    @GetMapping("/{id}")
    public LeasingApplication getApplication(@PathVariable Long id) {
        return applicationService.getApplication(id);
    }

    @GetMapping
    public List<LeasingApplication> getApplications(
            @RequestParam(required = false) LeasingApplicationStatus status) {
        if (status != null) {
            return applicationService.getApplicationsByStatus(status);
        }
        throw new IllegalArgumentException("Status parameter is required");
    }

    @PostMapping("/{id}/decision")
    public LeasingApplication processDecision(@PathVariable Long id) {
        return applicationService.processDecision(id);
    }
}