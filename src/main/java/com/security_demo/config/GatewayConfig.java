package com.security_demo.config;

import org.springframework.beans.factory.annotation.*;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    // Read endpoint of services from application.yml
    @Value("${services.admin-service.url}")
    String adminServiceUrl;

    @Value("${services.trade-service.url}")
    String tradingServiceUrl;

    @Value("${services.fund-service.url}")
    String fundServiceUrl;

    @Value("${services.auth-service.url}")
    String authServiceUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth routes - no authentication required
                .route("auth-service", r -> r.path("/auth/**")
                        .uri(authServiceUrl))

                .route("auth-service_xyz", r -> r.path("/auth/xyz/**")
                        .uri(authServiceUrl))

                // Admin routes - requires ADMIN role
                .route("admin-service", r -> r.path("/admin/**")
                        .filters(f -> f.filter(new JwtAuthenticationGatewayFilterFactory()
                                .apply(config -> config.setRequiredRole("ADMIN"))))
                        .uri(adminServiceUrl))

                // User routes - requires USER role
                .route("user-service", r -> r.path("/user/**")
                        .filters(f -> f.filter(new JwtAuthenticationGatewayFilterFactory()
                                .apply(config -> config.setRequiredRole("USER"))))
                        .uri(authServiceUrl))

                // Trading routes - requires TRADER role
                .route("trading-service", r -> r.path("/trade/**")
                        .filters(f -> f.filter(new JwtAuthenticationGatewayFilterFactory()
                                .apply(config -> config.setRequiredRole("TRADER"))))
                        .uri(tradingServiceUrl))

                // Fund routes - requires TRADER role
                .route("fund-service", r -> r.path("/fund/**")
                        .filters(f -> f.filter(new JwtAuthenticationGatewayFilterFactory()
                                .apply(config -> config.setRequiredRole("TRADER"))))
                        .uri(fundServiceUrl))

                // Product routes - requires TRADER role
                .route("product-service", r -> r.path("/products/**")
                        .filters(f -> f.filter(new JwtAuthenticationGatewayFilterFactory()
                                .apply(config -> config.setRequiredRole("TRADER"))))
                        .uri(authServiceUrl))

                // Public routes - no authentication required
                .route("public-service", r -> r.path("/public/**")
                        .uri(authServiceUrl))
                .build();
    }
}
