package com.example.hexagonal.config;

import com.example.hexagonal.application.ports.inbound.RegisterCustomer;
import com.example.hexagonal.application.ports.outbound.AddressLookup;
import com.example.hexagonal.application.ports.outbound.CustomerRepository;
import com.example.hexagonal.application.use_cases.RegisterCustomerUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomerConfig {
    @Bean
    RegisterCustomer registerCustomer(CustomerRepository repository, AddressLookup lookup) {
        return new RegisterCustomerUseCase(repository, lookup);
    }
}
