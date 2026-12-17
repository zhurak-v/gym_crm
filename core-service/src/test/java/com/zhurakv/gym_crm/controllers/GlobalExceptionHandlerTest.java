package com.zhurakv.gym_crm.controllers;

import com.zhurakv.gym_crm.models.exceptions.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void validationExceptionIsBadRequestWithViolations() {
        // Act
        final ResponseEntity<ErrorResponse> response =
                this.handler.handle(new ValidationException("periodFrom", "must not be after periodTo"));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("VALIDATION_ERROR", response.getBody().code());
        assertEquals("periodFrom", response.getBody().violations().get(0).field());
    }

}
