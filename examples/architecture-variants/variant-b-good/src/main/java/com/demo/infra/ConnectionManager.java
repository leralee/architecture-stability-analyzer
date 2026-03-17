package com.demo.infra;

public class ConnectionManager {
    private final DbClient dbClient = new DbClient();

    public boolean ping() {
        String result = dbClient.query("select 1");
        return !result.isBlank();
    }
}
