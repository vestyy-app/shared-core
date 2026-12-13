package com.vestio.common.error;

/** API failure with HTTP status 401; has no dependency on an HTTP framework. */
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        this(CommonErrorCode.ERR_UNAUTHORIZED, message);
    }

    public UnauthorizedException(ErrorCode code, String message) {
        super(401, code, message);
    }

    public UnauthorizedException(ErrorCode code, String message, Throwable cause) {
        super(401, code, message, cause);
    }
}
