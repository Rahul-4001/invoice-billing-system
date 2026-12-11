package com.example.billing.repository;

import com.example.billing.entity.BillingJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingJobRepository extends JpaRepository<BillingJob, Long> {
}
