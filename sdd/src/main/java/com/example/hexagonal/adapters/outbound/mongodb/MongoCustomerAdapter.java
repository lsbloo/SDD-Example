package com.example.hexagonal.adapters.outbound.mongodb;

import com.example.hexagonal.application.domain.Address;
import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import com.example.hexagonal.application.ports.outbound.CustomerRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import static com.example.hexagonal.application.domain.CustomerRegistrationException.Code.*;

@Repository
public class MongoCustomerAdapter implements CustomerRepository {
    private final MongoTemplate mongo;

    public MongoCustomerAdapter(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public boolean existsByCpf(String cpf) {
        try {
            return mongo.exists(Query.query(Criteria.where("cpf").is(cpf)), CustomerDocument.class);
        } catch (DataAccessException exception) {
            throw new CustomerRegistrationException(PERSISTENCE_UNAVAILABLE, "Persistência indisponível", exception);
        }
    }

    @Override
    public Customer save(Customer customer) {
        Address address = customer.address();
        CustomerDocument document = new CustomerDocument(customer.id(), customer.name(), customer.cpf(),
                customer.zipCode(), new CustomerDocument.AddressDocument(address.street(), address.city(), address.state()));
        try {
            CustomerDocument saved = mongo.insert(document);
            return new Customer(saved.id(), saved.name(), saved.cpf(), saved.zipCode(), address);
        } catch (DuplicateKeyException exception) {
            throw new CustomerRegistrationException(DUPLICATE_CPF, "CPF já está em uso", exception);
        } catch (DataAccessException exception) {
            throw new CustomerRegistrationException(PERSISTENCE_UNAVAILABLE, "Persistência indisponível", exception);
        }
    }
}
