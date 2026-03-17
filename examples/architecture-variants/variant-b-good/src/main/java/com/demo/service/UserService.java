package com.demo.service;

import com.demo.analytics.AuditService;
import com.demo.model.User;
import com.demo.repo.UserRepository;
import com.demo.util.LegacyMapper;
import com.demo.util.UserIdValidator;

public class UserService {
    private final UserRepository userRepository = new UserRepository();
    private final AuditService auditService = new AuditService();
    private final UserIdValidator validator = new UserIdValidator();
    private final LegacyMapper mapper = new LegacyMapper();

    public User getUser(String id) {
        if (!validator.isValid(id)) {
            throw new IllegalArgumentException("invalid user id");
        }

        User user = userRepository.findById(id);
        auditService.track("getUser:" + id);
        mapper.mapUserSnapshot(user);
        return user;
    }
}
