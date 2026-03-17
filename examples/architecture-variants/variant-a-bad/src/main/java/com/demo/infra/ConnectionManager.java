package com.demo.infra;

import com.demo.service.BillingService;

public class ConnectionManager {
    private final BillingService billingService;

    public ConnectionManager(BillingService billingService) {
        this.billingService = billingService;
    }

    public boolean ping() {
        return billingService.isBillingAlive();
    }
}
