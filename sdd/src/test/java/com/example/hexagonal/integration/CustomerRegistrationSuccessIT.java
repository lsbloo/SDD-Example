package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;
import org.bson.Document;
import tools.jackson.databind.json.JsonMapper;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class CustomerRegistrationSuccessIT extends IntegrationTestBase {
    @Test
    void registersAndPersistsReturnedAddress() throws Exception {
        WIREMOCK.stubFor(get(urlEqualTo("/addresses/01310100"))
                .willReturn(okJson("{\"street\":\"Rua Hexagonal\",\"city\":\"Uberlândia\",\"state\":\"Minas Gerais\"}")));
        var response = post("{\"name\":\"Maria\",\"cpf\":\"123.456.789-09\",\"zipCode\":\"01310-100\"}");
        assertEquals(201, response.statusCode());
        var body = JsonMapper.builder().build().readTree(response.body());
        assertEquals("Maria", body.path("name").asString());
        assertEquals("12345678909", body.path("cpf").asString());
        assertEquals("01310100", body.path("zipCode").asString());
        assertEquals("Rua Hexagonal", body.path("address").path("street").asString());
        assertEquals("Uberlândia", body.path("address").path("city").asString());
        assertEquals("Minas Gerais", body.path("address").path("state").asString());
        assertEquals(1, count());
        var document = mongo.getCollection("customers").find().first();
        assertNotNull(document);
        assertNotNull(document.get("_id"));
        assertEquals("Maria", document.getString("name"));
        assertEquals("12345678909", document.getString("cpf"));
        assertEquals("01310100", document.getString("zipCode"));
        Document address = document.get("address", Document.class);
        assertEquals("Rua Hexagonal", address.getString("street"));
        assertEquals("Uberlândia", address.getString("city"));
        assertEquals("Minas Gerais", address.getString("state"));
        WIREMOCK.verify(1, getRequestedFor(urlEqualTo("/addresses/01310100")));
    }
}
