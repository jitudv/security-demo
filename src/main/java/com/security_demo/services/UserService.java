package com.security_demo.services;


import com.security_demo.Entities.*;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserEntity createUser(UserEntity user);
    Optional<UserEntity> getUserById(Long id);
    Optional<UserEntity> getUserByUsername(String username);
    List<UserEntity> getAllUsers();
    UserEntity updateUser(Long id, UserEntity user);
    void deleteUser(Long id);
    UserEntity assignRoles(Long userId, List<Long> roleIds);
    UserEntity removeRole(Long userId, Long roleId);
    Optional<UserEntity> login(String username, String password);
    // Add method to create an account
    com.security_demo.Entities.Account createAccount();

    void assignRolesToUserEntity(UserEntity user, List<String> roles);
}
