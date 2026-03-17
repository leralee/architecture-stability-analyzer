package com.demo.service;

import com.demo.infra.ConnectionManager;

public class HealthCheckService {
    private final ConnectionManager connectionManager = new ConnectionManager();

    public boolean check() {
        return connectionManager.ping();
    }
}
