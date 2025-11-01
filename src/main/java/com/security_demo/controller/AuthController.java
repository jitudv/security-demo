package com.security_demo.controller;

import com.security_demo.Entities.*;
import com.security_demo.dto.*;
import com.security_demo.services.*;
import com.security_demo.util.AppConstant;
import org.springframework.beans.factory.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserService userService;

    // health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Auth Service is up and running");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        logger.info("Login attempt for user: {}", request.getUsername());

        Optional<UserEntity> optionalUser = userService.login(request.getUsername(), request.getPassword());
        if (optionalUser.isPresent()) {

            UserEntity user = optionalUser.get();
            logger.info("User found: {}", user.getUsername());
            Set<String> roleNames = user.getRoles().stream()
                    .map(RoleEntity::getName)
                    .collect(Collectors.toSet());
            String token = jwtService.generateToken(user.getUsername(), roleNames.toString());
            logger.info("Login successful for user: {}", request.getUsername());
            return ResponseEntity.ok(new AuthResponse(token));
        }
        logger.warn("Login failed for user: {}", request.getUsername());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(AppConstant.USER_INVALID_CREDENTIALS));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody String refreshToken) {
        // Validate and parse the refresh token, then generate a new access token
        String newAccessToken = jwtService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(new AuthResponse(newAccessToken));
    }

    //endpoint for logging out
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // Invalidate the token (this could be done by adding it to a blacklist or similar)
            jwtService.invalidateToken(token);
            logger.info("User logged out successfully.");
            return ResponseEntity.ok("Logged out successfully");
        }
        logger.warn("Logout failed: No valid token provided.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid token");
    }

}