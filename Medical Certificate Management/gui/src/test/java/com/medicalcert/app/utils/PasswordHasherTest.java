package com.medicalcert.app.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void acceptsTheRightPasswordAndRejectsAWrongOne() {
        String stored = PasswordHasher.hash("correct horse");
        assertTrue(PasswordHasher.verify("correct horse", stored));
        assertFalse(PasswordHasher.verify("correct horsf", stored));
        assertFalse(PasswordHasher.verify(null, stored));
    }

    @Test
    void samePasswordGetsADifferentSaltEachTime() {
        assertNotEquals(PasswordHasher.hash("123"), PasswordHasher.hash("123"));
    }

    @Test
    void neverStoresThePasswordItself() {
        String stored = PasswordHasher.hash("hunter2-secret");
        assertTrue(PasswordHasher.isHashed(stored));
        assertFalse(stored.contains("hunter2-secret"));
    }

    @Test
    void plainTextAndMalformedValuesNeverMatch() {
        assertFalse(PasswordHasher.verify("123", "123"));
        assertFalse(PasswordHasher.verify("123", null));
        assertFalse(PasswordHasher.verify("123", "pbkdf2$too$short"));
        assertFalse(PasswordHasher.verify("123", "pbkdf2$abc$AAAA$AAAA"));
        assertFalse(PasswordHasher.verify("123", "pbkdf2$1$not base64!$AAAA"));
    }

    @Test
    void temporaryPasswordsAreTenCharactersAndDiffer() {
        String first = PasswordHasher.temporaryPassword();
        assertEquals(10, first.length());
        assertNotEquals(first, PasswordHasher.temporaryPassword());
    }
}
