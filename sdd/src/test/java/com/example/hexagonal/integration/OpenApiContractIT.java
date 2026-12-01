package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiContractIT extends IntegrationTestBase {
    @Test
    void exposesDocumentation() throws Exception {
        var response = HTTP.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v3/api-docs")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        JsonNode generated = JsonMapper.builder().build().readTree(response.body());
        Map<?, ?> contract = new Yaml().load(Files.readString(Path.of("specs/001-customer-registration/contracts/openapi.yaml")));
        Map<?, ?> paths = (Map<?, ?>) contract.get("paths");
        Map<?, ?> operation = (Map<?, ?>) ((Map<?, ?>) paths.get("/customers")).get("post");
        JsonNode actualOperation = generated.path("paths").path("/customers").path("post");
        assertEquals(operation.get("operationId"), actualOperation.path("operationId").asString());
        assertTrue(actualOperation.path("requestBody").path("required").asBoolean());
        assertEquals("#/components/schemas/CustomerRequest", actualOperation.path("requestBody")
                .path("content").path("application/json").path("schema").path("$ref").asString());
        for (Object status : ((Map<?, ?>) operation.get("responses")).keySet()) {
            assertTrue(actualOperation.path("responses").has(status.toString()), status.toString());
            Map<?, ?> expectedResponse = (Map<?, ?>) ((Map<?, ?>) operation.get("responses")).get(status);
            Map<?, ?> expectedContent = (Map<?, ?>) expectedResponse.get("content");
            Map<?, ?> expectedJson = (Map<?, ?>) expectedContent.get("application/json");
            Map<?, ?> expectedSchema = (Map<?, ?>) expectedJson.get("schema");
            assertEquals(expectedSchema.get("$ref"), actualOperation.path("responses").path(status.toString())
                    .path("content").path("application/json").path("schema").path("$ref").asString());
        }
        Map<?, ?> schemas = (Map<?, ?>) ((Map<?, ?>) contract.get("components")).get("schemas");
        for (Object name : Set.of("CustomerRequest", "CustomerResponse", "Address", "Error")) {
            Map<?, ?> expected = (Map<?, ?>) schemas.get(name);
            JsonNode actual = generated.path("components").path("schemas").path(name.toString());
            assertTrue(actual.isObject(), name.toString());
            for (Object required : (Iterable<?>) expected.get("required")) {
                boolean found = false;
                for (JsonNode field : actual.path("required")) {
                    found |= required.toString().equals(field.asString());
                }
                assertTrue(found, name + "." + required + " must be required");
            }
            for (Object field : ((Map<?, ?>) expected.get("properties")).keySet()) {
                assertTrue(actual.path("properties").has(field.toString()), name + "." + field);
                Map<?, ?> expectedField = (Map<?, ?>) ((Map<?, ?>) expected.get("properties")).get(field);
                JsonNode actualField = actual.path("properties").path(field.toString());
                for (String key : Set.of("type", "pattern", "$ref")) {
                    if (expectedField.containsKey(key)) {
                        assertEquals(expectedField.get(key), actualField.path(key).asString(), name + "." + field + "." + key);
                    }
                }
            }
        }
        var ui = HTTP.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/swagger-ui/index.html")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, ui.statusCode());
    }
}
