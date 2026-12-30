package com.zhurakv.gym_crm.services.hasher.impl;

import com.zhurakv.gym_crm.services.auth.impl.ArgonPasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArgonPasswordHasherTest {

    private final ArgonPasswordHasher hasher = new ArgonPasswordHasher();

    @Test
    void hashReturnsArgon2idHashDifferentFromRawPassword() {
        // Act
        final String hash = this.hasher.hash("secret");

        // Assert
        assertTrue(hash.startsWith("$argon2id$"));
        assertNotEquals("secret", hash);
    }

    @Test
    void hashProducesDifferentHashesForSamePasswordBecauseOfSalt() {
        // Act
        final String first = this.hasher.hash("secret");
        final String second = this.hasher.hash("secret");

        // Assert
        assertNotEquals(first, second);
    }

    @Test
    void verifyReturnsTrueWhenPasswordMatchesHash() {
        // Arrange
        final String hash = this.hasher.hash("secret");

        // Act
        final boolean verified = this.hasher.verify("secret", hash);

        // Assert
        assertTrue(verified);
    }

    @Test
    void verifyReturnsFalseWhenPasswordDoesNotMatchHash() {
        // Arrange
        final String hash = this.hasher.hash("secret");

        // Act
        final boolean verified = this.hasher.verify("Secret", hash);

        // Assert
        assertFalse(verified);
    }

    @Test
    void hashSupportsEmptyPassword() {
        // Arrange
        final String hash = this.hasher.hash("");

        // Act
        final boolean verified = this.hasher.verify("", hash);

        // Assert
        assertTrue(verified);
    }

    @Test
    void hashAndVerifyThrowNullPointerExceptionWhenPasswordIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> this.hasher.hash(null));
        assertThrows(NullPointerException.class, () -> this.hasher.verify(null, "hash"));
    }

}
