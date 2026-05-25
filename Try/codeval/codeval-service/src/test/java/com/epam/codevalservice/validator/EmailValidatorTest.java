package com.epam.codevalservice.validator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("EmailValidator unit tests")
class EmailValidatorTest {

    private final EmailValidator validator = new EmailValidator();
    private static final String EMAIL = "john.doe@epam.com";
    @Test
    void normalizeNullOrBlankReturnsEmpty() {
        assertEquals("", validator.normalize(null));
        assertEquals("", validator.normalize(""));
        assertEquals("", validator.normalize("   "));
    }

    @Test
    void normalizeMixedCaseAndSpacesReturnsTrimmedLowercase() {
        assertEquals(EMAIL, validator.normalize("  John.Doe@Epam.Com  "));
    }

    @Test
    void validateEpamDomainValidDomainDoesNotThrow() {
        validator.validateEpamDomain(EMAIL);
    }

    @Test
    void validateEpamDomainInvalidDomainThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> validator.validateEpamDomain("john@gmail.com"));
        assertThrows(IllegalArgumentException.class, () -> validator.validateEpamDomain(null));
    }

    @Test
    void normalizeAndValidateValidEmailReturnsNormalizedEmail() {
        assertEquals(EMAIL, validator.normalizeAndValidate(" JOHN.DOE@EPAM.COM "));
    }

    @Test
    void normalizeAndValidateInvalidEmailThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> validator.normalizeAndValidate("bad@other.com"));
        assertThrows(IllegalArgumentException.class, () -> validator.normalizeAndValidate("   "));
    }
}