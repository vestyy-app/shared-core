package com.vestio.common.error;

/** API failure with HTTP status 500; has no dependency on an HTTP framework. */
public class InternalException extends ApiException {
    public InternalException(String message) {
        this(CommonErrorCode.ERR_INTERNAL_SERVER_ERROR, message);
    }

    public InternalException(ErrorCode code, String message) {
        super(500, code, message);
    }

    public InternalException(ErrorCode code, String message, Throwable cause) {
        super(500, code, message, cause);
    }
}
