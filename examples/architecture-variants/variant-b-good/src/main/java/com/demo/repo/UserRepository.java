package com.demo.repo;

import com.demo.infra.DbClient;
import com.demo.model.User;

public class UserRepository {
    private final DbClient dbClient = new DbClient();

    public User findById(String id) {
        dbClient.query("select * from users where id='" + id + "'");
        return new User(id, "demo");
    }
}
