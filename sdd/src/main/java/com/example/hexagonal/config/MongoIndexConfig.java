package com.example.hexagonal.config;

import com.example.hexagonal.adapters.outbound.mongodb.CustomerDocument;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexConfig {
    @Bean
    SmartInitializingSingleton ensureCustomerCpfIndex(MongoTemplate mongo) {
        return () -> {
            try {
                mongo.indexOps(CustomerDocument.class)
                        .ensureIndex(new Index().on("cpf", Sort.Direction.ASC).unique().named("unique_cpf"));
            } catch (DataAccessException exception) {
                throw new IllegalStateException("Falha ao criar índice único de CPF: "
                        + exception.getClass().getSimpleName());
            }
        };
    }
}
