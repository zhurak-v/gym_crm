package com.zhurakv.gym_crm.models.exceptions;

import java.util.List;

public class ValidationException extends AppException {

    private static final String CODE = "VALIDATION_ERROR";

    private final List<FieldViolation> violations;

    public ValidationException(final String message) {
        super(CODE, message);
        this.violations = List.of();
    }

    public ValidationException(final String field, final String message) {
        super(CODE, field + " " + message);
        this.violations = List.of(new FieldViolation(field, message));
    }

    public ValidationException(final String message, final List<FieldViolation> violations) {
        super(CODE, message);
        this.violations = List.copyOf(violations);
    }

    public List<FieldViolation> violations() {
        return this.violations;
    }

    public record FieldViolation(String field, String message) {}

}
