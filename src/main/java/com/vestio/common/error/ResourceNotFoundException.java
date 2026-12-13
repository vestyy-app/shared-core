package com.vestio.common.error;

/** API failure with HTTP status 404; has no dependency on an HTTP framework. */
public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String message) {
        this(CommonErrorCode.ERR_RESOURCE_NOT_FOUND, message);
    }

    public ResourceNotFoundException(ErrorCode code, String message) {
        super(404, code, message);
    }

    public ResourceNotFoundException(ErrorCode code, String message, Throwable cause) {
        super(404, code, message, cause);
    }
}
