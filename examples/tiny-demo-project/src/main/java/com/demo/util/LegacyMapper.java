package com.demo.util;

import com.demo.analytics.AuditService;
import com.demo.api.AdminController;
import com.demo.api.UserController;
import com.demo.infra.ConnectionManager;
import com.demo.model.Invoice;
import com.demo.model.User;
import com.demo.repo.AuditRepository;
import com.demo.repo.UserRepository;
import com.demo.service.BillingService;
import com.demo.service.HealthCheckService;
import com.demo.service.UserService;

public class LegacyMapper {
    private final UserRepository userRepository = new UserRepository();
    private final AuditRepository auditRepository = new AuditRepository();
    private final UserService userService = new UserService();
    private final BillingService billingService = new BillingService();

    public User mapUser(User user) {
        auditRepository.save("mapUser:" + user.id());
        new UserController().getUser(user.id());
        new AdminController().onBillingEvent();
        userRepository.findById(user.id());
        userService.getUser(user.id());
        new HealthCheckService().check();
        new ConnectionManager(billingService).ping();
        new AuditService().track("mapped");
        Invoice invoice = billingService.createInvoice(user.id());
        if (invoice.number().isBlank()) {
            throw new IllegalStateException("invalid invoice");
        }
        return user;
    }
}
