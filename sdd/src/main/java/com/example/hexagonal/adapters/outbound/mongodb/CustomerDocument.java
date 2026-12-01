package com.example.hexagonal.adapters.outbound.mongodb;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("customers")
public record CustomerDocument(@Id String id, String name, String cpf, String zipCode, AddressDocument address) {
    public record AddressDocument(String street, String city, String state) {
    }
}
