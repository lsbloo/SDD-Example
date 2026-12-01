package com.example.hexagonal.integration;

import com.example.hexagonal.config.Application;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class IntegrationTestBase {
    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0.14");
    static final WireMockServer WIREMOCK = new WireMockServer(wireMockConfig().dynamicPort());
    static final HttpClient HTTP = HttpClient.newHttpClient();

    @LocalServerPort
    int port;
    @Autowired
    MongoTemplate mongo;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        if (!WIREMOCK.isRunning()) {
            WIREMOCK.start();
        }
        registry.add("spring.mongodb.uri", MONGO::getReplicaSetUrl);
        registry.add("address.service.url", WIREMOCK::baseUrl);
    }

    @BeforeEach
    void resetFixtures() {
        WIREMOCK.resetAll();
        mongo.remove(new org.springframework.data.mongodb.core.query.Query(), "customers");
    }

    HttpResponse<String> post(String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/customers"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return HTTP.send(request, HttpResponse.BodyHandlers.ofString());
    }

    long count() {
        return mongo.getCollection("customers").countDocuments();
    }
}
