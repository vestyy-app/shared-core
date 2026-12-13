package com.vestio.common.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiExceptionTest {
    private enum ApplicationError implements ErrorCode { ERR_CUSTOM_FAILURE }

    @Test void preservesApplicationErrorCodeAndCauseWithoutSpring() {
        IllegalStateException cause = new IllegalStateException("Underlying failure");
        InternalException exception = new InternalException(ApplicationError.ERR_CUSTOM_FAILURE, "Operation failed", cause);
        assertEquals(500, exception.getStatus());
        assertSame(ApplicationError.ERR_CUSTOM_FAILURE, exception.getErrorCode());
        assertEquals("Operation failed", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test void typedExceptionsExposeStableTransportMetadata() {
        ApiException[] exceptions = {
                new BadRequestException("Invalid input"), new UnauthorizedException("Sign in"),
                new ForbiddenException("Forbidden"), new ResourceNotFoundException("Missing"),
                new ResourceAlreadyExistsException("Duplicate"), new InternalException("Failure")};
        int[] statuses = {400, 401, 403, 404, 409, 500};
        for (int index = 0; index < exceptions.length; index++) {
            assertEquals(statuses[index], exceptions[index].getStatus());
            assertNotNull(exceptions[index].getErrorCode().name());
        }
    }

    @Test void rejectsInvalidErrorContracts() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApiException(200, ApplicationError.ERR_CUSTOM_FAILURE, "Invalid status"));
        assertThrows(NullPointerException.class, () -> new ApiException(400, null, "Missing code"));
        assertThrows(IllegalArgumentException.class, () -> new ApiException(400, () -> " ", "Blank code"));
    }
}
