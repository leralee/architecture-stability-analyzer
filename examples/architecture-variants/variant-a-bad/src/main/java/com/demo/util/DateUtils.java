package com.demo.util;

import java.time.Instant;

public class DateUtils {
    public String nowIso() {
        return Instant.now().toString();
    }
}
