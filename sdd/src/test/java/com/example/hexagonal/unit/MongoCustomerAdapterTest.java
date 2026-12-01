package com.example.hexagonal.unit;

import com.example.hexagonal.adapters.outbound.mongodb.MongoCustomerAdapter;
import com.example.hexagonal.adapters.outbound.mongodb.CustomerDocument;
import com.example.hexagonal.application.domain.Address;
import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MongoCustomerAdapterTest {
    private final MongoTemplate mongo = mock(MongoTemplate.class);
    private final MongoCustomerAdapter adapter = new MongoCustomerAdapter(mongo);
    private final Customer customer = new Customer(null, "Maria", "12345678909", "01310100",
            new Address("Rua", "Cidade", "Estado"));

    @Test
    void mapsDuplicateInsertToConflict() {
        when(mongo.insert(any(CustomerDocument.class))).thenThrow(new DuplicateKeyException("duplicate"));
        assertEquals(CustomerRegistrationException.Code.DUPLICATE_CPF,
                assertThrows(CustomerRegistrationException.class, () -> adapter.save(customer)).code());
    }

    @Test
    void mapsDatabaseFailures() {
        when(mongo.exists(any(), any(Class.class))).thenThrow(new DataAccessResourceFailureException("unavailable"));
        assertEquals(CustomerRegistrationException.Code.PERSISTENCE_UNAVAILABLE,
                assertThrows(CustomerRegistrationException.class, () -> adapter.existsByCpf(customer.cpf())).code());
        when(mongo.insert(any(CustomerDocument.class))).thenThrow(new DataAccessResourceFailureException("unavailable"));
        assertEquals(CustomerRegistrationException.Code.PERSISTENCE_UNAVAILABLE,
                assertThrows(CustomerRegistrationException.class, () -> adapter.save(customer)).code());
    }
}
