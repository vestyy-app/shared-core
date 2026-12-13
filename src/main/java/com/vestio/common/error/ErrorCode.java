package com.vestio.common.error;

/** Stable application error identifier; application enums implement this interface directly. */
@FunctionalInterface
public interface ErrorCode {
    String name();
}
