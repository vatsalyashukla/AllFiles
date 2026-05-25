package com.epam.codevalservice.event;

public record PasswordResetTokenCreatedEvent(String email, String token) {
}
