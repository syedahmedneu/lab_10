package com.mycompany.lab_10.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link PasswordHasher}.
 *
 * @author syedahmed
 * @version 1.0
 */
class PasswordHasherTest {

    @Test
    void correctPasswordMatches() {
        assertTrue(PasswordHasher.matches("s3cret-pass", PasswordHasher.hash("s3cret-pass")));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        assertFalse(PasswordHasher.matches("other", PasswordHasher.hash("s3cret-pass")));
    }

    @Test
    void sameInputGivesDifferentHashesBecauseOfSalt() {
        assertNotEquals(PasswordHasher.hash("same"), PasswordHasher.hash("same"));
    }

    @Test
    void malformedStoredValueIsRejected() {
        assertFalse(PasswordHasher.matches("x", "not-a-hash"));
    }
}
