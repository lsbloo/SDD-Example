package com.example.hexagonal.unit;

import com.example.hexagonal.application.domain.Address;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {
    @Test
    void retainsCompleteAddress() {
        assertEquals("Minas Gerais", new Address("Rua", "Cidade", "Minas Gerais").state());
    }

    @Test
    void rejectsMissingAddressFields() {
        assertThrows(CustomerRegistrationException.class, () -> new Address(null, "Cidade", "Estado"));
        assertThrows(CustomerRegistrationException.class, () -> new Address("Rua", "", "Estado"));
        assertThrows(CustomerRegistrationException.class, () -> new Address("Rua", "Cidade", "  "));
    }
}
