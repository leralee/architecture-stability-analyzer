package com.demo.util;

import com.demo.model.User;

public class LegacyMapper {
    private final DateUtils dateUtils = new DateUtils();

    public String mapUserSnapshot(User user) {
        return user.id() + ":" + user.name() + ":" + dateUtils.nowIso();
    }
}
