package com.Hqm.common.exception;

public class BusinessException extends RuntimeException {

    private final StatusCode statusCode;

    public BusinessException(StatusCode statusCode) {
        super(statusCode.message());
        this.statusCode = statusCode;
    }

    public StatusCode getErrorCode() {
        return statusCode;
    }
}
