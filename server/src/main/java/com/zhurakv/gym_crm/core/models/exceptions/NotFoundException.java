package com.zhurakv.gym_crm.core.models.exceptions;

public class NotFoundException extends AppException {

    private static final String CODE = "NOT_FOUND";

    public NotFoundException(final String code, final String message) {
        super(code, message);
    }

    public NotFoundException(final String message) {
        super(CODE, message);
    }

}
