package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class DuplicateCustomerIT extends IntegrationTestBase {
    private static final String REQUEST = "{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"01310100\"}";

    @Test
    void rejectsEquivalentCpfWithoutChangingOriginal() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(okJson(
                "{\"street\":\"Rua\",\"city\":\"Cidade\",\"state\":\"Estado\"}")));
        assertEquals(201, post(REQUEST).statusCode());
        var response = post("{\"name\":\"Outra\",\"cpf\":\"123.456.789-09\",\"zipCode\":\"01310100\"}");
        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("CPF já está em uso"));
        assertEquals(1, count());
        assertEquals("Maria", mongo.getCollection("customers").find().first().getString("name"));
    }

    @Test
    void allowsOnlyOneConcurrentRegistration() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(okJson(
                "{\"street\":\"Rua\",\"city\":\"Cidade\",\"state\":\"Estado\"}").withFixedDelay(100)));
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> post(REQUEST).statusCode());
            var second = executor.submit(() -> post(REQUEST).statusCode());
            assertEquals(610, first.get() + second.get());
            assertEquals(1, count());
        }
    }
}
