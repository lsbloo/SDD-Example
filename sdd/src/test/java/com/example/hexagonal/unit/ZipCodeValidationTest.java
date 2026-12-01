package com.example.hexagonal.unit;

import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZipCodeValidationTest {
    @Test
    void acceptsOnlySupportedFormats() {
        assertEquals("01310100", Customer.normalizeZipCode("01310-100"));
        assertEquals("01310100", Customer.normalizeZipCode("01310100"));
        assertThrows(CustomerRegistrationException.class, () -> Customer.normalizeZipCode("0131-0100"));
        assertThrows(CustomerRegistrationException.class, () -> Customer.normalizeZipCode(null));
    }
}
