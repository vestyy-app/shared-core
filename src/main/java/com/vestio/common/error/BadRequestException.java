package com.vestio.common.error;

/** API failure with HTTP status 400; has no dependency on an HTTP framework. */
public class BadRequestException extends ApiException {
    public BadRequestException(String message) {
        this(CommonErrorCode.ERR_BAD_REQUEST, message);
    }

    public BadRequestException(ErrorCode code, String message) {
        super(400, code, message);
    }

    public BadRequestException(ErrorCode code, String message, Throwable cause) {
        super(400, code, message, cause);
    }
}
