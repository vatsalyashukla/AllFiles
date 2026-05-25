package com.epam.codevalservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SignupRequestDto(@Email @NotBlank String email, @NotBlank @Pattern(
        regexp=REGEX,
        message="Invalid password format"
) String password) {
    private static final String REGEX =
            "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)\\S{6,}$";
}
