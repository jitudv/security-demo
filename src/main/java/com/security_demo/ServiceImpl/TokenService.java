package com.security_demo.ServiceImpl;

import com.security_demo.Entities.TokenEntity;
import com.security_demo.repository.TokenRepository;
import com.security_demo.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TokenService {

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private JwtService jwtService;

    @Transactional
    public TokenEntity saveToken(String token, String username, LocalDateTime expiresAt) {
        TokenEntity tokenEntity = new TokenEntity();
        tokenEntity.setToken(token);
        tokenEntity.setUsername(username);
        tokenEntity.setExpiresAt(expiresAt);
        tokenEntity.setCreatedAt(LocalDateTime.now());
        tokenEntity.setIsActive(true);
        return tokenRepository.save(tokenEntity);
    }

    public Optional<TokenEntity> findValidToken(String token) {
        return tokenRepository.findValidToken(token, LocalDateTime.now());
    }

    public boolean isTokenValid(String token) {
        Optional<TokenEntity> tokenEntity = findValidToken(token);
        return tokenEntity.isPresent() && jwtService.isTokenValid(token);
    }

    @Transactional
    public void logout(String username) {
        tokenRepository.deactivateAllTokensForUser(username);
    }

    @Transactional
    public void logoutByToken(String token) {
        Optional<TokenEntity> tokenEntity = tokenRepository.findByTokenAndIsActiveTrue(token);
        if (tokenEntity.isPresent()) {
            TokenEntity entity = tokenEntity.get();
            entity.setIsActive(false);
            tokenRepository.save(entity);
        }
    }

    @Transactional
    public void cleanupExpiredTokens() {
        tokenRepository.deactivateExpiredTokens(LocalDateTime.now());
    }

    public List<TokenEntity> getActiveTokensForUser(String username) {
        return tokenRepository.findByUsernameAndIsActiveTrue(username);
    }
}
