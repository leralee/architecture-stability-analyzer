package com.demo.analytics;

import com.demo.repo.AuditRepository;

public class AuditService {
    private final AuditRepository auditRepository = new AuditRepository();

    public void track(String event) {
        auditRepository.save(event);
    }
}
