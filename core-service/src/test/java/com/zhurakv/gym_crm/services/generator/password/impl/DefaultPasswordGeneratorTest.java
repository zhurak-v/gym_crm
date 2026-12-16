package com.zhurakv.gym_crm.services.generator.password.impl;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultPasswordGeneratorTest {

    private static final String ALLOWED_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";

    private final DefaultPasswordGenerator generator = new DefaultPasswordGenerator();

    @Test
    void generateReturnsTenCharacterPassword() {
        // Act
        final String password = this.generator.generate();

        // Assert
        assertNotNull(password);
        assertEquals(10, password.length());
    }

    @Test
    void generateUsesOnlyAllowedCharacters() {
        // Act
        final String password = this.generator.generate();

        // Assert
        for (int i = 0; i < password.length(); i++) {
            final char symbol = password.charAt(i);
            assertTrue(ALLOWED_CHARACTERS.indexOf(symbol) >= 0);
        }
    }

    @Test
    void generateProducesRandomPasswordsAcrossInvocations() {
        // Arrange
        final Set<String> generated = new HashSet<>();

        // Act
        for (int i = 0; i < 20; i++) {
            generated.add(this.generator.generate());
        }

        // Assert
        assertTrue(generated.size() > 1);
    }

}
