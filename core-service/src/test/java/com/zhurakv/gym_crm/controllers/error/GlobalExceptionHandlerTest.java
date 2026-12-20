package com.zhurakv.gym_crm.controllers.error;

import com.zhurakv.gym_crm.models.exceptions.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.NoHandlerFoundException;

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

    @Test
    void noHandlerFoundExceptionIsNotFound() {
        // Act
        final ResponseEntity<ErrorResponse> response =
                this.handler.handleNotFound(new NoHandlerFoundException("GET", "/missing", HttpHeaders.EMPTY));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("NOT_FOUND", response.getBody().code());
    }

}
