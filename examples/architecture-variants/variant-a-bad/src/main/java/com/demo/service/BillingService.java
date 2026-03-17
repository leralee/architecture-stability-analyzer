package com.demo.service;

import com.demo.api.AdminController;
import com.demo.model.Invoice;
import com.demo.repo.AuditRepository;

public class BillingService {
    private final AuditRepository auditRepository = new AuditRepository();

    public Invoice createInvoice(String userId) {
        auditRepository.save("invoice:" + userId);
        new AdminController().onBillingEvent();
        return new Invoice("INV-" + userId);
    }

    public boolean isBillingAlive() {
        return true;
    }
}
