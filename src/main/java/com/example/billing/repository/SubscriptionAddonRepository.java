package com.example.billing.repository;

import com.example.billing.entity.SubscriptionAddon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionAddonRepository extends JpaRepository<SubscriptionAddon, Long> {
}
