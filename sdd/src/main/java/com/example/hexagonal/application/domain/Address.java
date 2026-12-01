package com.example.hexagonal.application.domain;

import static com.example.hexagonal.application.domain.CustomerRegistrationException.Code.INCOMPLETE_ADDRESS;

public record Address(String street, String city, String state) {
    public Address {
        if (street == null || street.isBlank() || city == null || city.isBlank()
                || state == null || state.isBlank()) {
            throw new CustomerRegistrationException(INCOMPLETE_ADDRESS, "Endereço incompleto");
        }
    }
}
