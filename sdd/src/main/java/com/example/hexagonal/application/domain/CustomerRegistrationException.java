package com.example.hexagonal.application.domain;

public class CustomerRegistrationException extends RuntimeException {
    public enum Code {
        INVALID_NAME, INVALID_CPF, INVALID_ZIP_CODE, ADDRESS_NOT_FOUND, DUPLICATE_CPF,
        INCOMPLETE_ADDRESS, SERVICE_UNAVAILABLE, SERVICE_TIMEOUT, INVALID_SERVICE_RESPONSE,
        PERSISTENCE_UNAVAILABLE
    }

    private final Code code;

    public CustomerRegistrationException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public CustomerRegistrationException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public Code code() {
        return code;
    }
}
