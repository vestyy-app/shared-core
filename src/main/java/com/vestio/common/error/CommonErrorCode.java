package com.vestio.common.error;

/** Generic defaults; applications can define their own domain error enums. */
public enum CommonErrorCode implements ErrorCode {
    ERR_BAD_REQUEST,
    ERR_UNAUTHORIZED,
    ERR_FORBIDDEN,
    ERR_RESOURCE_NOT_FOUND,
    ERR_RESOURCE_ALREADY_EXISTS,
    ERR_INTERNAL_SERVER_ERROR
}
