package com.epam.codevalservice.service;

import io.jsonwebtoken.Claims;

public interface JwtService {
    String generateToken(Long userId, String email, String role);

    Claims parseToken(String token);

    long getExpirationSeconds();
}
