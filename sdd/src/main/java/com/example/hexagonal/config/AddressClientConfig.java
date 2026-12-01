package com.example.hexagonal.config;

import com.example.hexagonal.adapters.outbound.address.AddressDeadline;
import feign.Client;
import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AddressClientConfig {
    @Bean
    Client addressHttpClient() {
        return new AddressDeadline();
    }

    @Bean
    Retryer addressRetryer() {
        return Retryer.NEVER_RETRY;
    }
}
