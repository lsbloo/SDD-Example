package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class AddressServiceFailureIT extends IntegrationTestBase {
    private static final String REQUEST = "{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"01310100\"}";

    @Test
    void rejectsIncompleteAddress() throws Exception {
        for (String body : new String[] {
                "{\"city\":\"Cidade\",\"state\":\"Estado\"}",
                "{\"street\":null,\"city\":\"Cidade\",\"state\":\"Estado\"}",
                "{\"street\":\"Rua\",\"city\":\"\",\"state\":\"Estado\"}"
        }) {
            WIREMOCK.resetAll();
            WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(okJson(body)));
            assertEquals(422, post(REQUEST).statusCode(), body);
            assertEquals(0, count());
        }
    }

    @Test
    void rejectsMalformedResponse() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(okJson("{")));
        assertEquals(502, post(REQUEST).statusCode());
        assertEquals(0, count());
    }

    @Test
    void reportsUnavailableService() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(serverError()));
        assertEquals(503, post(REQUEST).statusCode());
        assertEquals(0, count());
    }

    @Test
    void treatsUnexpectedStatusAsIntegrationFailure() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*")).willReturn(aResponse().withStatus(418)));
        assertEquals(502, post(REQUEST).statusCode());
        assertEquals(0, count());
    }

    @Test
    void treatsDisconnectedServiceAsUnavailableWithoutRetrying() throws Exception {
        WIREMOCK.stubFor(get(urlPathMatching("/addresses/.*"))
                .willReturn(aResponse().withFault(com.github.tomakehurst.wiremock.http.Fault.CONNECTION_RESET_BY_PEER)));
        assertEquals(503, post(REQUEST).statusCode());
        assertEquals(0, count());
        WIREMOCK.verify(1, getRequestedFor(urlPathMatching("/addresses/.*")));
    }
}
