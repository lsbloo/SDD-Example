package com.example.hexagonal.adapters.outbound.address;

import com.example.hexagonal.application.domain.Address;
import com.example.hexagonal.application.domain.CustomerRegistrationException;
import com.example.hexagonal.application.ports.outbound.AddressLookup;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.stereotype.Component;

import java.net.SocketTimeoutException;

import static com.example.hexagonal.application.domain.CustomerRegistrationException.Code.*;

@Component
public class FeignAddressAdapter implements AddressLookup {
    private final AddressFeignClient client;

    public FeignAddressAdapter(AddressFeignClient client) {
        this.client = client;
    }

    @Override
    public Address findByZipCode(String zipCode) {
        try {
            AddressFeignClient.AddressResponse response = client.find(zipCode);
            if (response == null) {
                throw new CustomerRegistrationException(INCOMPLETE_ADDRESS, "Endereço incompleto");
            }
            return new Address(response.street(), response.city(), response.state());
        } catch (DecodeException exception) {
            throw new CustomerRegistrationException(INVALID_SERVICE_RESPONSE, "Resposta inválida do serviço de endereços", exception);
        } catch (RetryableException exception) {
            if (hasTimeout(exception)) {
                throw new CustomerRegistrationException(SERVICE_TIMEOUT, "Serviço de endereços excedeu o prazo", exception);
            }
            throw new CustomerRegistrationException(SERVICE_UNAVAILABLE, "Serviço de endereços indisponível", exception);
        } catch (FeignException exception) {
            if (exception.status() == 404) {
                throw new CustomerRegistrationException(ADDRESS_NOT_FOUND, "Endereço não encontrado", exception);
            }
            if (exception.status() >= 500) {
                throw new CustomerRegistrationException(SERVICE_UNAVAILABLE, "Serviço de endereços indisponível", exception);
            }
            throw new CustomerRegistrationException(INVALID_SERVICE_RESPONSE, "Resposta inválida do serviço de endereços", exception);
        }
    }

    private boolean hasTimeout(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException) {
                return true;
            }
        }
        return false;
    }
}
