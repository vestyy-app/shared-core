package com.vestio.common.error;

/** API failure with HTTP status 403; has no dependency on an HTTP framework. */
public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        this(CommonErrorCode.ERR_FORBIDDEN, message);
    }

    public ForbiddenException(ErrorCode code, String message) {
        super(403, code, message);
    }

    public ForbiddenException(ErrorCode code, String message, Throwable cause) {
        super(403, code, message, cause);
    }
}
