package com.security_demo.ServiceImpl;

import com.security_demo.dto.CreateUserRequest;
import com.security_demo.dto.CreateUserResponse;
import com.security_demo.Entities.UserEntity;
import com.security_demo.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminUserServiceImpl implements AdminUserService {
    @Autowired
    private UserService userService;

    @Override
    public CreateUserResponse createUser(CreateUserRequest request) {
        var account = userService.createAccount();
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobile());
        user.setAccount(account);
        // Assign roles if needed (assuming a method exists)
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            userService.assignRolesToUserEntity(user, request.getRoles());
        }
        UserEntity savedUser = userService.createUser(user);
        CreateUserResponse response = new CreateUserResponse();
        response.setUserId(savedUser.getId());
        response.setUsername(savedUser.getUsername());
        response.setAccountNumber(account.getAccountNumber());
        response.setMessage("User created successfully");
        return response;
    }

    @Override
    public String deleteUser(Long userId) {
        userService.deleteUser(userId);
        return "User deleted successfully.";
    }
}
