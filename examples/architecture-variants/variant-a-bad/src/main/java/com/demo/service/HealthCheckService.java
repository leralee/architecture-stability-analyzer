package com.demo.service;

import com.demo.infra.ConnectionManager;

public class HealthCheckService {
    private final ConnectionManager connectionManager;

    public HealthCheckService() {
        this.connectionManager = new ConnectionManager(new BillingService());
    }

    public boolean check() {
        return connectionManager.ping();
    }
}
