package com.example.hexagonal.application.ports.outbound;

import com.example.hexagonal.application.domain.Address;

public interface AddressLookup {
    Address findByZipCode(String zipCode);
}
