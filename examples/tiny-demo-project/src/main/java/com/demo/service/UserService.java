package com.demo.service;

import com.demo.analytics.AuditService;
import com.demo.model.User;
import com.demo.repo.UserRepository;
import com.demo.util.LegacyMapper;

public class UserService {
    private final UserRepository userRepository = new UserRepository();
    private final AuditService auditService = new AuditService();
    private final LegacyMapper mapper = new LegacyMapper();

    public User getUser(String id) {
        User user = userRepository.findById(id);
        auditService.track("getUser:" + id);
        mapper.mapUser(user);
        return user;
    }
}
