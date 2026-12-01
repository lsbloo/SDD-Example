package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class InvalidCpfIT extends IntegrationTestBase {
    @Test
    void rejectsInvalidCpfWithoutLookupOrPersistence() throws Exception {
        var response = post("{\"name\":\"Maria\",\"cpf\":\"12345678900\",\"zipCode\":\"01310100\"}");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("CPF inválido"));
        assertEquals(0, count());
        WIREMOCK.verify(0, getRequestedFor(urlMatching(".*")));
    }
}
