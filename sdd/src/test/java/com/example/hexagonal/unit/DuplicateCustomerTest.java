package com.example.hexagonal.unit;

import com.example.hexagonal.application.domain.CustomerRegistrationException;
import com.example.hexagonal.application.ports.outbound.AddressLookup;
import com.example.hexagonal.application.ports.outbound.CustomerRepository;
import com.example.hexagonal.application.use_cases.RegisterCustomerUseCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DuplicateCustomerTest {
    @Test
    void rejectsExistingCpfWithoutSavingOrCallingService() {
        var repository = mock(CustomerRepository.class);
        var lookup = mock(AddressLookup.class);
        when(repository.existsByCpf("12345678909")).thenReturn(true);
        var useCase = new RegisterCustomerUseCase(repository, lookup);
        var exception = assertThrows(CustomerRegistrationException.class,
                () -> useCase.register("Maria", "123.456.789-09", "01310100"));
        assertEquals(CustomerRegistrationException.Code.DUPLICATE_CPF, exception.code());
        verify(repository, never()).save(any());
        verifyNoInteractions(lookup);
    }
}
