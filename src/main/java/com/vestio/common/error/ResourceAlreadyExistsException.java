package com.vestio.common.error;

/** API failure with HTTP status 409; has no dependency on an HTTP framework. */
public class ResourceAlreadyExistsException extends ApiException {
    public ResourceAlreadyExistsException(String message) {
        this(CommonErrorCode.ERR_RESOURCE_ALREADY_EXISTS, message);
    }

    public ResourceAlreadyExistsException(ErrorCode code, String message) {
        super(409, code, message);
    }

    public ResourceAlreadyExistsException(ErrorCode code, String message, Throwable cause) {
        super(409, code, message, cause);
    }
}
