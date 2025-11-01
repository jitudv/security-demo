package com.security_demo.config;

import com.security_demo.services.JwtService;
import com.security_demo.ServiceImpl.TokenService;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationGatewayFilterFactory extends AbstractGatewayFilterFactory<JwtAuthenticationGatewayFilterFactory.Config> {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TokenService tokenService;

    public JwtAuthenticationGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            try {
                if (!tokenService.isTokenValid(token)) {
                    return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
                }

                String username = jwtService.extractUsername(token);
                String roles = jwtService.extractRoles(token);

                // Check role-based access
                if (config.getRequiredRole() != null && !roles.contains(config.getRequiredRole())) {
                    return onError(exchange, "Insufficient privileges", HttpStatus.FORBIDDEN);
                }

                // Add user info to headers for downstream services
                ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(r -> r.header("X-User-Name", username)
                               .header("X-User-Roles", roles))
                    .build();

                return chain.filter(modifiedExchange);

            } catch (Exception e) {
                return onError(exchange, "Token validation failed", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        return exchange.getResponse().setComplete();
    }

    @Setter
    @Getter
    public static class Config {
        private String requiredRole;

    }
}
