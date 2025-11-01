package com.security_demo.repository;

import com.security_demo.Entities.TokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<TokenEntity, Long> {

    Optional<TokenEntity> findByTokenAndIsActiveTrue(String token);

    List<TokenEntity> findByUsernameAndIsActiveTrue(String username);

    @Modifying
    @Query("UPDATE TokenEntity t SET t.isActive = false WHERE t.username = :username")
    void deactivateAllTokensForUser(@Param("username") String username);

    @Modifying
    @Query("UPDATE TokenEntity t SET t.isActive = false WHERE t.expiresAt < :now")
    void deactivateExpiredTokens(@Param("now") LocalDateTime now);

    @Query("SELECT t FROM TokenEntity t WHERE t.token = :token AND t.isActive = true AND t.expiresAt > :now")
    Optional<TokenEntity> findValidToken(@Param("token") String token, @Param("now") LocalDateTime now);
}
