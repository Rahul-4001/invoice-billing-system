package com.example.billing.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import javax.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "addon")
public class Addon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "addon_id")
    private Long addonId;

    @Column(name = "addon_name")
    private String addonName;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "billing_type")
    private String billingType;

    @JsonIgnore
    @OneToMany(mappedBy = "addon", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubscriptionAddon> subscriptionAddons;

    public Addon() {
    }

    public Long getAddonId() {
        return addonId;
    }

    public void setAddonId(Long addonId) {
        this.addonId = addonId;
    }

    public String getAddonName() {
        return addonName;
    }

    public void setAddonName(String addonName) {
        this.addonName = addonName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getBillingType() {
        return billingType;
    }

    public void setBillingType(String billingType) {
        this.billingType = billingType;
    }

    public List<SubscriptionAddon> getSubscriptionAddons() {
        return subscriptionAddons;
    }

    public void setSubscriptionAddons(List<SubscriptionAddon> subscriptionAddons) {
        this.subscriptionAddons = subscriptionAddons;
    }
}
