package com.zhurakv.gym_crm.models.exceptions;

public class ForbiddenException extends AppException {

    private static final String CODE = "FORBIDDEN";

    public ForbiddenException(final String code, final String message) {
        super(code, message);
    }

    public ForbiddenException(final String message) {
        super(CODE, message);
    }

}
