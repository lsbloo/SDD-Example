package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvalidInputIT extends IntegrationTestBase {
    @Test
    void rejectsBlankRequiredFieldsAndMalformedJson() throws Exception {
        var noName = post("{\"name\":\"\",\"cpf\":\"12345678909\",\"zipCode\":\"01310100\"}");
        assertEquals(400, noName.statusCode());
        assertTrue(noName.body().contains("Nome inválido"));
        var noCpf = post("{\"name\":\"Maria\",\"cpf\":\"\",\"zipCode\":\"01310100\"}");
        assertEquals(400, noCpf.statusCode());
        assertTrue(noCpf.body().contains("CPF inválido"));
        var noZip = post("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"\"}");
        assertEquals(400, noZip.statusCode());
        assertTrue(noZip.body().contains("Endereço não encontrado"));
        assertEquals(400, post("{").statusCode());
        assertEquals(0, count());
    }
}
