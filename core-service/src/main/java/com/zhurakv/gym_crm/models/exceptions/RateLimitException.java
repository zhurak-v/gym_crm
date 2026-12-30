package com.zhurakv.gym_crm.models.exceptions;

public class RateLimitException extends AppException {

    private static final String CODE = "RATE_LIMIT_EXCEEDED";

    public RateLimitException(final String code, final String message) {
        super(code, message);
    }

    public RateLimitException(final String message) {
        super(CODE, message);
    }

}
