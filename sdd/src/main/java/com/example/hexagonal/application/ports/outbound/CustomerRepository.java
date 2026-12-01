package com.example.hexagonal.application.ports.outbound;

import com.example.hexagonal.application.domain.Customer;

public interface CustomerRepository {
    boolean existsByCpf(String cpf);
    Customer save(Customer customer);
}
