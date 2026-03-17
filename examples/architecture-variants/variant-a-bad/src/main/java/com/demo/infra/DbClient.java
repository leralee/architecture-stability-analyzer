package com.demo.infra;

import com.demo.util.DateUtils;

public class DbClient {
    private final DateUtils dateUtils = new DateUtils();

    public String query(String sql) {
        return "[" + dateUtils.nowIso() + "] " + sql;
    }
}
