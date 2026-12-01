package com.example.hexagonal.config;

import com.mongodb.client.MongoClients;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

@Testcontainers
class MongoIndexIT {
    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0.14");

    @Test
    void failsToCreateUniqueIndexWhenExistingDataHasDuplicates() {
        try (var client = MongoClients.create(MONGO.getReplicaSetUrl())) {
            MongoTemplate mongo = new MongoTemplate(client, "index_test");
            mongo.getCollection("customers").insertOne(new Document("cpf", "12345678909"));
            mongo.getCollection("customers").insertOne(new Document("cpf", "12345678909"));
            var runner = new MongoIndexConfig().ensureCustomerCpfIndex(mongo);
            var failure = assertThrows(IllegalStateException.class, runner::afterSingletonsInstantiated);
            assertFalse(failure.toString().contains("12345678909"));
            assertNull(failure.getCause());
        }
    }
}
