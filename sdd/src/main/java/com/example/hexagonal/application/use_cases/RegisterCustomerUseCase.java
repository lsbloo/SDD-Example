package com.example.hexagonal.application.use_cases;

import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import com.example.hexagonal.application.ports.inbound.RegisterCustomer;
import com.example.hexagonal.application.ports.outbound.AddressLookup;
import com.example.hexagonal.application.ports.outbound.CustomerRepository;

import static com.example.hexagonal.application.domain.CustomerRegistrationException.Code.DUPLICATE_CPF;

public class RegisterCustomerUseCase implements RegisterCustomer {
    private final CustomerRepository repository;
    private final AddressLookup lookup;

    public RegisterCustomerUseCase(CustomerRepository repository, AddressLookup lookup) {
        this.repository = repository;
        this.lookup = lookup;
    }

    @Override
    public Customer register(String name, String cpf, String zipCode) {
        Customer.validateName(name);
        String normalizedCpf = Customer.normalizeCpf(cpf);
        String normalizedZip = Customer.normalizeZipCode(zipCode);
        if (repository.existsByCpf(normalizedCpf)) {
            throw new CustomerRegistrationException(DUPLICATE_CPF, "CPF já está em uso");
        }
        return repository.save(new Customer(null, name, normalizedCpf, normalizedZip,
                lookup.findByZipCode(normalizedZip)));
    }
}
