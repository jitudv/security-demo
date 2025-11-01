package com.security_demo.controller;

import com.security_demo.Entities.UserEntity;
import com.security_demo.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // endpoint to get account details of user
    @GetMapping("/{userId}/account")
    public ResponseEntity<?> getUserAccount(@PathVariable Long userId) {
        return userService.getUserById(userId)
                .map(user -> ResponseEntity.ok(user.getAccount()))
                .orElse(ResponseEntity.notFound().build());
    }

    // change password endpoint
    @PutMapping("/{userId}/change-password")
    public ResponseEntity<String> changePassword(@PathVariable Long userId, @RequestParam String newPassword) {
        return userService.getUserById(userId)
                .map(user -> {
                    user.setPassword(newPassword);
                    userService.createUser(user); // Save the updated user
                    return ResponseEntity.ok("Password changed successfully");
                })
                .orElse(ResponseEntity.notFound().build());
    }

}