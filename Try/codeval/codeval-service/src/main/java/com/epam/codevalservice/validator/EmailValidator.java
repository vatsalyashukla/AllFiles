package com.epam.codevalservice.validator;

import org.springframework.stereotype.Component;
import java.util.Locale;

/**
 * Email validation and normalization utility.
 * Separated into single-responsibility component to isolate email concerns.
 * 
 * Provides:
 * - Email normalization (lowercase, trim)
 * - EPAM domain validation (@epam.com enforcement)
 * - Combined normalization and validation
 */
@Component
public class EmailValidator {

  private static final String EPAM_DOMAIN = "@epam.com";

  /**
   * Normalizes email to lowercase with trimming.
   * Does NOT validate domain.
   *
   * @param email raw email input
   * @return normalized email (lowercase, trimmed)
   */
  public String normalize(String email) {
    if (email == null || email.isBlank()) {
      return "";
    }
    return email.trim().toLowerCase(Locale.ROOT);
  }

  /**
   * Validates that email belongs to EPAM domain (@epam.com).
   * Assumes email is already normalized.
   *
   * @param email normalized email address
   * @throws IllegalArgumentException if not @epam.com domain
   */
  public void validateEpamDomain(String email) {
    if (email == null || !email.endsWith(EPAM_DOMAIN)) {
      throw new IllegalArgumentException("Only EPAM email addresses (@epam.com) are allowed");
    }
  }

  /**
   * Normalizes and validates email in one call.
   * Combines normalize() and validateEpamDomain() for convenience.
   *
   * @param email raw email input
   * @return normalized email
   * @throws IllegalArgumentException if validation fails
   */
  public String normalizeAndValidate(String email) {
    String normalized = normalize(email);
    validateEpamDomain(normalized);
    return normalized;
  }
}
