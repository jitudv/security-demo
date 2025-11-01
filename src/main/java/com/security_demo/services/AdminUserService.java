package com.security_demo.services;

import com.security_demo.dto.CreateUserRequest;
import com.security_demo.dto.CreateUserResponse;

public interface AdminUserService {
    CreateUserResponse createUser(CreateUserRequest request);

    String deleteUser(Long userId);
}

