package com.example.hexagonal.unit;

import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CpfValidationTest {
    @Test
    void normalizesValidCpfAndRejectsInvalidValues() {
        assertEquals("12345678909", Customer.normalizeCpf("123.456.789-09"));
        assertEquals("12345678909", Customer.normalizeCpf("12345678909"));
        assertThrows(CustomerRegistrationException.class, () -> Customer.normalizeCpf("12345678900"));
        assertThrows(CustomerRegistrationException.class, () -> Customer.normalizeCpf("11111111111"));
        assertThrows(CustomerRegistrationException.class, () -> Customer.normalizeCpf(null));
        assertThrows(CustomerRegistrationException.class, () -> Customer.normalizeCpf("123-456-78909"));
    }
}
