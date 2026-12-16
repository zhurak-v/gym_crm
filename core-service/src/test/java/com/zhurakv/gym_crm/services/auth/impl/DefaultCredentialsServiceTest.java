package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.GeneratedPassword;
import com.zhurakv.gym_crm.services.generator.password.PasswordGenerator;
import com.zhurakv.gym_crm.services.hasher.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultCredentialsServiceTest {

    @Mock
    private PasswordGenerator passwordGenerator;
    @Mock
    private PasswordHasher passwordHasher;
    @InjectMocks
    private DefaultCredentialsService service;

    @Test
    void generateReturnsGeneratedRawPasswordAndItsHash() {
        // Arrange
        when(this.passwordGenerator.generate()).thenReturn("raw-secret");
        when(this.passwordHasher.hash("raw-secret")).thenReturn("hashed-secret");

        // Act
        final GeneratedPassword generated = this.service.generate();

        // Assert
        assertEquals(new GeneratedPassword("raw-secret", "hashed-secret"), generated);
        verify(this.passwordGenerator).generate();
        verify(this.passwordHasher).hash("raw-secret");
    }

    @Test
    void generateSkipsHashingWhenPasswordGenerationFails() {
        // Arrange
        when(this.passwordGenerator.generate()).thenThrow(new IllegalStateException("rng failure"));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> this.service.generate());
        verifyNoInteractions(this.passwordHasher);
    }

}
