package com.example.gateway_service.infastructure.config;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.gateway_service.domain.user.vo.RoleType;

import reactor.core.publisher.Mono;

@Component
public class AuthorizationFilter implements WebFilter {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private static final Map<String, RoleType> routeRole = Map.of(
        "/api/products", RoleType.USER, // GET /api/products (lista) é público, mas POST/PUT/DELETE precisa de ADMIN
        "/api/carts", RoleType.USER,
        "/api/orders", RoleType.USER,
        "/api/admin", RoleType.ADMIN
    );

    private boolean isAuthorized(String path, RoleType role) {
        for (Map.Entry<String, RoleType> entry : routeRole.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                return role.covers(entry.getValue());
            }
        }

        return true;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();

        // allow anonymous access to cart endpoints for local development
        if (path.startsWith("/api/carts") || path.startsWith("/carts")) {
            return chain.filter(exchange);
        }

        // Rotas públicas (Auth e Products GET)
        if (path.startsWith("/api/auth") || (path.startsWith("/api/products") && request.getMethod().matches("GET"))) {
            return chain.filter(exchange);
        }

        // Verifica se a rota existe na nossa lista de rotas protegidas
        if (routeRole.entrySet().stream().noneMatch(entry -> path.startsWith(entry.getKey()))) {
            // Se não for uma rota protegida explicitamente, mas também não for pública, requer autenticação básica (USER)
            // Isso cobre /api/products POST/PUT/DELETE, /api/carts, /api/orders
            if (path.startsWith("/api/")) {
                // Continua para a verificação de token abaixo
            } else {
                return chain.filter(exchange); // Rotas que não são /api/* (ex: frontend)
            }
        }

        // Verifica se o token existe no header Authorization e se ele inicia com "Bearer "
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String token = authHeader.substring(7);
        DecodedJWT jwt;
        try {
            Algorithm algorithm = Algorithm.HMAC256(jwtSecret.getBytes(StandardCharsets.UTF_8));
            JWTVerifier verifier = JWT.require(algorithm).build();
            jwt = verifier.verify(token);
        } catch (Exception e) {
            return unauthorized(exchange);
        }

        String tokenType = jwt.getClaim("type").asString();
        if (!tokenType.equals("access")) {
            return unauthorized(exchange);
        }

        String usrRoleType = jwt.getClaim("role").asString();
        // Garantir que o prefixo ROLE_ está presente
        if (!usrRoleType.startsWith("ROLE_")) {
            usrRoleType = "ROLE_" + usrRoleType;
        }
        RoleType role = null;
        try {
            // Remove o prefixo ROLE_ para o enum
            String roleName = usrRoleType.replace("ROLE_", "");
            role = RoleType.valueOf(roleName);
        } catch (Exception e) {
            return unauthorized(exchange);
        }

        // Lógica de autorização mais detalhada
        RoleType requiredRole = RoleType.USER; // Padrão para rotas autenticadas

        if (path.startsWith("/api/products") && !request.getMethod().matches("GET")) {
            requiredRole = RoleType.ADMIN;
        } else if (path.startsWith("/api/admin")) {
            requiredRole = RoleType.ADMIN;
        } else if (path.startsWith("/api/carts") || path.startsWith("/api/orders")) {
            requiredRole = RoleType.USER;
        }

        if (!role.covers(requiredRole)) {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }
}
