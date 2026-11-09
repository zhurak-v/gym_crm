package com.zhurakv.gym_crm.core.models.exceptions;

public class ConflictException extends AppException {

    private static final String CODE = "CONFLICT";

    public ConflictException(final String code, final String message) {
        super(code, message);
    }

    public ConflictException(final String message) {
        super(CODE, message);
    }

}
