package com.example.hexagonal.adapters.inbound.http;

import com.example.hexagonal.application.domain.Customer;
import com.example.hexagonal.application.ports.inbound.RegisterCustomer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final RegisterCustomer registerCustomer;

    public CustomerController(RegisterCustomer registerCustomer) {
        this.registerCustomer = registerCustomer;
    }

    @Operation(operationId = "registerCustomer", summary = "Cadastra um cliente com endereço obtido pelo CEP")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Entrada inválida", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "CEP não encontrado", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "CPF já cadastrado", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Endereço incompleto", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Resposta externa inválida", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Serviço indisponível", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "504", description = "Tempo de consulta excedido", content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ErrorResponse.class)))
    })
    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse register(@Valid @RequestBody CustomerRequest request) {
        Customer customer = registerCustomer.register(request.name(), request.cpf(), request.zipCode());
        var address = customer.address();
        return new CustomerResponse(customer.name(), customer.cpf(), customer.zipCode(),
                new AddressResponse(address.street(), address.city(), address.state()));
    }

    public record CustomerRequest(@NotBlank String name, @NotBlank String cpf, @NotBlank String zipCode) {
    }

    @Schema(name = "Address")
    public record AddressResponse(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String street,
                                  @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String city,
                                  @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String state) {
    }

    public record CustomerResponse(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
                                   @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "^[0-9]{11}$") String cpf,
                                   @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern = "^[0-9]{8}$") String zipCode,
                                   @Schema(requiredMode = Schema.RequiredMode.REQUIRED) AddressResponse address) {
    }
}
