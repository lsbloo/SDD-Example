package com.example.hexagonal.application.domain;

import java.util.Objects;

import static com.example.hexagonal.application.domain.CustomerRegistrationException.Code.*;

public record Customer(String id, String name, String cpf, String zipCode, Address address) {
    public Customer {
        validateName(name);
        cpf = normalizeCpf(cpf);
        zipCode = normalizeZipCode(zipCode);
        Objects.requireNonNull(address, "address");
    }

    public static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new CustomerRegistrationException(INVALID_NAME, "Nome inválido");
        }
    }

    public static String normalizeCpf(String value) {
        if (value == null || !value.matches("(?:[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2})")) {
            throw new CustomerRegistrationException(INVALID_CPF, "CPF inválido");
        }
        String cpf = value.replace(".", "").replace("-", "");
        if (cpf.chars().distinct().count() == 1 || digit(cpf, 9) != cpf.charAt(9) - '0'
                || digit(cpf, 10) != cpf.charAt(10) - '0') {
            throw new CustomerRegistrationException(INVALID_CPF, "CPF inválido");
        }
        return cpf;
    }

    private static int digit(String cpf, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += (cpf.charAt(i) - '0') * (length + 1 - i);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    public static String normalizeZipCode(String value) {
        if (value == null || !value.matches("(?:[0-9]{8}|[0-9]{5}-[0-9]{3})")) {
            throw new CustomerRegistrationException(INVALID_ZIP_CODE, "Endereço não encontrado");
        }
        return value.replace("-", "");
    }
}
