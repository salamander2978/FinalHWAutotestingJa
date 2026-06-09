package com.example.api.core.http;

/**
 * Unchecked wrapper for transport-level failures (I/O errors, malformed URIs) so that
 * the domain services and tests can keep clean signatures and focus on assertions.
 */
public class ApiException extends RuntimeException {

    public ApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
