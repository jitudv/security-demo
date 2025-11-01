package com.security_demo.ServiceImpl;

import com.security_demo.Entities.*;
import com.security_demo.repository.*;
import com.security_demo.services.*;
import com.security_demo.util.AppConstant;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class JwtServiceImpl implements JwtService {
    private static final String SECRET_KEY = AppConstant.JWT_SECRET_KEY;

    // Simple in-memory blacklist for demonstration (not for production use)
    private static final Set<String> tokenBlacklist = Collections.synchronizedSet(new HashSet<>());

    public String generateToken(String username, String role) {

        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
                .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    @Override
    public String extractUsername(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String extractRoles(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.get("role", String.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean isTokenValid(String token) {
        try {
            if (tokenBlacklist.contains(token)) {
                return false;
            }
            Claims claims = extractClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Refreshes the access token using the provided refresh token.
     * In a real application, you would validate the refresh token and generate a new access token.
     *
     * @param refreshToken The refresh token to use for generating a new access token.
     * @return A new access token as a string.
     */
    @Override
    public String refreshAccessToken(String refreshToken) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY.getBytes())
                    .build()
                    .parseClaimsJws(refreshToken)
                    .getBody();
            String username = claims.getSubject();
            Object role = claims.get("role");
            // Generate a new access token (valid for 1 hour)
            return Jwts.builder()
                    .setSubject(username)
                    .claim("role", role)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                    .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            // Invalid or expired refresh token
            return "";
        }
    }

    @Override
    public void invalidateToken(String token) {
        // Add the token to the blacklist
        tokenBlacklist.add(token);
        System.out.println("Token invalidated and added to blacklist: " + token);
    }
    // Utility method to check if a token is blacklisted
    public boolean isTokenBlacklisted(String token) {
        return tokenBlacklist.contains(token);
    }

    @Service
    public static class UserServiceImpl implements UserService {
        @Autowired
        private UserRepository userRepository;
        @Autowired
        private AccountRepository accountRepository;
        @Autowired
        private RoleRepository roleRepository;

        @Override
        public Account createAccount() {
            Account account = new Account();
            return accountRepository.save(account);
        }

        @Override
        public void assignRolesToUserEntity(UserEntity user, List<String> roles) {
            // Assuming roles are stored in a RoleEntity and you have a method to find roles by name
            for (String roleName : roles) {
                Optional<RoleEntity> roleOptional = roleRepository.findByName(roleName);
                if (roleOptional.isPresent()) {
                    RoleEntity role = roleOptional.get();
                    user.getRoles().add(role);
                } else {
                    // Handle the case where the role does not exist
                    throw new RuntimeException("Role not found: " + roleName);
                }
            }
        }

        // ...implement other UserService methods as needed (empty or throw UnsupportedOperationException for now)...
        @Override
        public UserEntity createUser(UserEntity user) {
            // Save the user with the associated account
            return userRepository.save(user);
        }

        @Override
        public Optional<UserEntity> getUserById(Long id) {
            return userRepository.findById(id);
        }

        @Override
        public Optional<UserEntity> getUserByUsername(String username) {
            return userRepository.findByUsername(username);
        }

        @Override
        public List<UserEntity> getAllUsers() {
            return userRepository.findAll();
        }

        @Override
        public UserEntity updateUser(Long id, UserEntity user) {
            Optional<UserEntity> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                UserEntity existingUser = optionalUser.get();
                existingUser.setUsername(user.getUsername());
                existingUser.setPassword(user.getPassword());
                existingUser.setEmail(user.getEmail());
                existingUser.setMobileNumber(user.getMobileNumber());
                // Update roles if needed
                existingUser.setRoles(user.getRoles());
                return userRepository.save(existingUser);
            } else {
                throw new RuntimeException("User not found with id: " + id);
            }
        }

        @Override
        public void deleteUser(Long id) {
            Optional<UserEntity> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                userRepository.delete(optionalUser.get());
            } else {
                throw new RuntimeException("User not found with id: " + id);
            }
        }

        @Override
        public UserEntity assignRoles(Long userId, List<Long> roleIds) {
            Optional<UserEntity> optionalUser = userRepository.findById(userId);
            if (optionalUser.isPresent()) {
                UserEntity user = optionalUser.get();
                for (Long roleId : roleIds) {
                    // Assuming you have a method to find roles by ID
                    Optional<RoleEntity> roleOptional = roleRepository.findById(roleId);
                    roleOptional.ifPresent(role -> user.getRoles().add(role));
                }
                return userRepository.save(user);
            }
            return null; // or throw an exception
        }

        @Override
        public UserEntity removeRole(Long userId, Long roleId) {
            Optional<UserEntity> optionalUser = userRepository.findById(userId);
            if (optionalUser.isPresent()) {
                UserEntity user = optionalUser.get();
                user.getRoles().removeIf(role -> role.getId().equals(roleId));
                return userRepository.save(user);
            }
            return null; // or throw an exception
        }

        @Override
        public Optional<UserEntity> login(String username, String password) {
            Optional<UserEntity> userOpt = userRepository.findByUsername(username);
            if (userOpt.isPresent()) {
                UserEntity user = userOpt.get();
                if (user.getPassword().equals(password)) {
                    return Optional.of(user);
                }
            }
            return Optional.empty();
        }
    }
}
