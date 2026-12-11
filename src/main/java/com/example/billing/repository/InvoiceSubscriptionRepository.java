package com.example.billing.repository;

import com.example.billing.entity.InvoiceSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceSubscriptionRepository extends JpaRepository<InvoiceSubscription, Long> {
}
