package com.example.hexagonal.application.ports.inbound;

import com.example.hexagonal.application.domain.Customer;

public interface RegisterCustomer {
    Customer register(String name, String cpf, String zipCode);
}
