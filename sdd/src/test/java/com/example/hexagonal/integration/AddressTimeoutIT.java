package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class AddressTimeoutIT extends IntegrationTestBase {
    @Test
    void timesOutWithoutSavingOrRetrying() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(okJson(
                "{\"street\":\"Rua\",\"city\":\"Cidade\",\"state\":\"Estado\"}").withFixedDelay(2500)));
        var response = post("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"01310100\"}");
        assertEquals(504, response.statusCode());
        Thread.sleep(800);
        assertEquals(0, count());
        WIREMOCK.verify(1, getRequestedFor(urlPathMatching("/addresses/.*")));
    }

    @Test
    void enforcesDeadlineWhileResponseBodyArrivesSlowly() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(okJson(
                "{\"street\":\"Rua\",\"city\":\"Cidade\",\"state\":\"Estado\"}")
                .withChunkedDribbleDelay(10, 4000)));
        var response = post("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"01310100\"}");
        assertEquals(504, response.statusCode());
        Thread.sleep(2300);
        assertEquals(0, count());
        WIREMOCK.verify(1, getRequestedFor(urlPathMatching("/addresses/.*")));
    }
}
