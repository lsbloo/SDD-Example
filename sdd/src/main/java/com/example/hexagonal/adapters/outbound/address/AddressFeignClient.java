package com.example.hexagonal.adapters.outbound.address;

import com.example.hexagonal.config.AddressClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "addresses", url = "${address.service.url}", configuration = AddressClientConfig.class)
public interface AddressFeignClient {
    @GetMapping("/addresses/{zipCode}")
    AddressResponse find(@PathVariable("zipCode") String zipCode);

    record AddressResponse(String street, String city, String state) {
    }
}
