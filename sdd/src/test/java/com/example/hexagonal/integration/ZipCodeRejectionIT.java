package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class ZipCodeRejectionIT extends IntegrationTestBase {
    @Test
    void rejectsMalformedZipBeforeLookup() throws Exception {
        var response = post("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"123\"}");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Endereço não encontrado"));
        assertEquals(0, count());
        WIREMOCK.verify(0, getRequestedFor(urlMatching(".*")));
    }

    @Test
    void mapsExternalNotFound() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(notFound()));
        var response = post("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"01310100\"}");
        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("Endereço não encontrado"));
        assertEquals(0, count());
    }
}
