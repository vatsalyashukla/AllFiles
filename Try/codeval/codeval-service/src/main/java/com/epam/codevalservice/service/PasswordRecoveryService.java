package com.epam.codevalservice.service;

public interface PasswordRecoveryService {

    String forgotPassword(String email);

    String resetPassword(String token, String newPassword);
}
