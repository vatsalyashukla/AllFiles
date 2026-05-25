package com.epam.codevalservice.dto;

public record AuthResponseDto(String token, long expiresIn, String role, String email) {
}
