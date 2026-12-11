package com.example.billing.repository;

import com.example.billing.entity.BillingJobItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingJobItemRepository extends JpaRepository<BillingJobItem, Long> {
}
