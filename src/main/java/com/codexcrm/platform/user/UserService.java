package com.codexcrm.platform.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserDtos.UserResponse create(UUID tenantId, UserDtos.UserRequest request) {
        UserEntity entity = new UserEntity();
        entity.setTenantId(tenantId);
        entity.setUsername(request.username());
        entity.setEmail(request.email());
        UserEntity saved = userRepository.save(entity);
        return new UserDtos.UserResponse(saved.getId(), saved.getTenantId(), saved.getUsername(), saved.getEmail(), saved.getCreatedAt());
    }
}
