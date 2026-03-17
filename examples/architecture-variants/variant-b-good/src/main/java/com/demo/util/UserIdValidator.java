package com.demo.util;

public class UserIdValidator {
    public boolean isValid(String id) {
        return id != null && !id.isBlank() && id.length() >= 2;
    }
}
