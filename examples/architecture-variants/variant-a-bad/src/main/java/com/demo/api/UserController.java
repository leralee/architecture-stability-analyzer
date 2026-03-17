package com.demo.api;

import com.demo.model.User;
import com.demo.service.UserService;

public class UserController {
    private final UserService userService = new UserService();

    public User getUser(String id) {
        return userService.getUser(id);
    }
}
