package com.epam.codevalservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequestDto(@Email @NotBlank String email) {
}
