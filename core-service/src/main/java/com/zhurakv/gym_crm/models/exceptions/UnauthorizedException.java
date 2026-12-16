package com.zhurakv.gym_crm.models.exceptions;

public class UnauthorizedException extends AppException {

    private static final String CODE = "UNAUTHORIZED";

    public UnauthorizedException(final String code, final String message) {
        super(code, message);
    }

    public UnauthorizedException(final String message) {
        super(CODE, message);
    }

}
