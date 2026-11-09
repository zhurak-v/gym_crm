package com.zhurakv.gym_crm.core.models.exceptions;

public class AppException extends RuntimeException {

    private final String code;

    public AppException(
            final String code,
            final String message
    ) {
        super(message);
        this.code = code;
    }

    public String code() {
        return this.code;
    }

}
