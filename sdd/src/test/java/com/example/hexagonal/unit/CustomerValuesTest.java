package com.example.hexagonal.unit;

import com.example.hexagonal.application.domain.Address;
import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerValuesTest {
    private final Address address = new Address("Rua Hexagonal", "Uberlândia", "Minas Gerais");

    @Test
    void normalizesValidIdentifiers() {
        Customer customer = new Customer(null, "Maria", "123.456.789-09", "01310-100", address);
        assertEquals("12345678909", customer.cpf());
        assertEquals("01310100", customer.zipCode());
    }

    @Test
    void rejectsBlankNameAndMalformedIdentifiers() {
        assertThrows(CustomerRegistrationException.class,
                () -> new Customer(null, " ", "12345678909", "01310100", address));
        assertThrows(CustomerRegistrationException.class,
                () -> new Customer(null, "Maria", "11111111111", "01310100", address));
        assertThrows(CustomerRegistrationException.class,
                () -> new Customer(null, "Maria", "12345678900", "01310100", address));
        assertThrows(CustomerRegistrationException.class,
                () -> new Customer(null, "Maria", "12345678909", "01310", address));
    }
}
