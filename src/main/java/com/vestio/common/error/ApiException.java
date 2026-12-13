package com.vestio.common.error;

import java.util.Objects;

/** Framework-independent API failure with a numeric HTTP status and an application error code. */
public class ApiException extends RuntimeException {
    private final int status;
    private final ErrorCode errorCode;

    public ApiException(int status, ErrorCode errorCode, String message) {
        this(status, errorCode, message, null);
    }

    public ApiException(int status, ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        if (status < 400 || status > 599) {
            throw new IllegalArgumentException("An API error requires an HTTP status between 400 and 599");
        }
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode");
        if (errorCode.name() == null || errorCode.name().isBlank()) {
            throw new IllegalArgumentException("An API error requires a non-blank error code");
        }
        this.status = status;
    }

    public int getStatus() { return status; }
    public ErrorCode getErrorCode() { return errorCode; }
}
