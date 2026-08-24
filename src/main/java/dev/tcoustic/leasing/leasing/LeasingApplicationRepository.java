package dev.tcoustic.leasing.leasing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeasingApplicationRepository extends JpaRepository<LeasingApplication, Long> {
    List<LeasingApplication> findByStatus(LeasingApplicationStatus status);
}