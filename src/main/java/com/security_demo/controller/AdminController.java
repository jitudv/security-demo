package com.security_demo.controller;

import com.security_demo.dto.*;
import com.security_demo.services.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminUserService adminUserService;

    /**
     * Endpoint to create a new user. Only accessible by admin users.
     *
     * @param request the request containing user details
     * @return the response containing created user details
     */

    // apply security annotations to restrict access for amdin use only

    @CrossOrigin(origins = "*", allowedHeaders = "*")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-user")
    public CreateUserResponse createUser(@RequestBody CreateUserRequest request) {
        return adminUserService.createUser(request);
    }

    // Endpoint to delete a user by ID. Only accessible by admin users.
    @CrossOrigin(origins = "*", allowedHeaders = "*")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete-user/{userId}")
    public String deleteUser(@PathVariable Long userId) {
        return adminUserService.deleteUser(userId);
    }

}
