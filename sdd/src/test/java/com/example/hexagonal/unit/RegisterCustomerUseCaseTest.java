package com.example.hexagonal.unit;

import com.example.hexagonal.application.domain.Address;
import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import com.example.hexagonal.application.ports.outbound.AddressLookup;
import com.example.hexagonal.application.ports.outbound.CustomerRepository;
import com.example.hexagonal.application.use_cases.RegisterCustomerUseCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterCustomerUseCaseTest {
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final AddressLookup lookup = mock(AddressLookup.class);
    private final RegisterCustomerUseCase useCase = new RegisterCustomerUseCase(repository, lookup);

    @Test
    void registersWithNormalizedIdentifiersAndAddress() {
        Address address = new Address("Rua", "Cidade", "Estado");
        when(lookup.findByZipCode("01310100")).thenReturn(address);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Customer result = useCase.register("Maria", "123.456.789-09", "01310-100");
        assertEquals("12345678909", result.cpf());
        assertEquals(address, result.address());
        verify(repository).existsByCpf("12345678909");
    }

    @Test
    void rejectsInvalidInputBeforeAccessingPorts() {
        assertThrows(CustomerRegistrationException.class, () -> useCase.register(" ", "12345678909", "01310100"));
        assertThrows(CustomerRegistrationException.class, () -> useCase.register("Maria", "11111111111", "01310100"));
        verifyNoInteractions(repository, lookup);
    }

    @Test
    void doesNotSaveWhenLookupFails() {
        when(lookup.findByZipCode(any())).thenThrow(new CustomerRegistrationException(
                CustomerRegistrationException.Code.SERVICE_UNAVAILABLE, "Unavailable"));
        assertThrows(CustomerRegistrationException.class, () -> useCase.register("Maria", "12345678909", "01310100"));
        verify(repository, never()).save(any());
    }

    @Test
    void propagatesPersistenceFailure() {
        when(lookup.findByZipCode(any())).thenReturn(new Address("Rua", "Cidade", "Estado"));
        when(repository.save(any())).thenThrow(new CustomerRegistrationException(
                CustomerRegistrationException.Code.PERSISTENCE_UNAVAILABLE, "Unavailable"));
        assertThrows(CustomerRegistrationException.class, () -> useCase.register("Maria", "12345678909", "01310100"));
    }
}
