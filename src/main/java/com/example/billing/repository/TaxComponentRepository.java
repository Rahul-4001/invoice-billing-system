package com.example.billing.repository;

import com.example.billing.entity.TaxComponent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxComponentRepository extends JpaRepository<TaxComponent, Long> {
}
