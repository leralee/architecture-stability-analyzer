package com.demo.repo;

import com.demo.infra.DbClient;

public class AuditRepository {
    private final DbClient dbClient = new DbClient();

    public void save(String event) {
        dbClient.query("insert into audit values('" + event + "')");
    }
}
