package com.demo.api;

import com.demo.service.HealthCheckService;

public class AdminController {
    private final HealthCheckService healthCheckService = new HealthCheckService();

    public boolean health() {
        return healthCheckService.check();
    }

    public void onBillingEvent() {
        healthCheckService.check();
    }
}
