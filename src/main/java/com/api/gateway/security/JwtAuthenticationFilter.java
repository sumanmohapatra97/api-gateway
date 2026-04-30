package com.api.gateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

	@Override
	public int getOrder() {
		return 0;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		ServerHttpRequest request = exchange.getRequest();
		System.out.println("JWT FILTER EXECUTED");

		if (request.getURI().getPath().contains("/api/auth")) {
			return chain.filter(exchange);
		}

		String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			throw new RuntimeException("Missing Authorization Header");
		}

		String token = authHeader.substring(7);

		if (!validateToken(token)) {
			throw new RuntimeException("Invalid Token");
		}

		return chain.filter(exchange);
	}

	/**
	 * 1. Token signature - Ensure token not modified 2. Expiry time 3. Issuer -
	 * Verify token created by Auth Service 4. User details
	 * 
	 * @param token
	 * @return
	 */
	public Boolean validateToken(String token) {
		return true;
	}

	@PostConstruct
	public void init() {
		System.out.println("JWT filter component registered");
	}

}
