package com.example.hexagonal.adapters.inbound.http;

import com.example.hexagonal.application.domain.CustomerRegistrationException;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @Schema(name = "Error")
    public record ErrorResponse(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
                                @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String message) {
    }

    @ExceptionHandler(CustomerRegistrationException.class)
    ResponseEntity<ErrorResponse> registrationError(CustomerRegistrationException exception) {
        HttpStatus status = switch (exception.code()) {
            case INVALID_NAME, INVALID_CPF, INVALID_ZIP_CODE -> HttpStatus.BAD_REQUEST;
            case ADDRESS_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case DUPLICATE_CPF -> HttpStatus.CONFLICT;
            case INCOMPLETE_ADDRESS -> HttpStatus.UNPROCESSABLE_ENTITY;
            case INVALID_SERVICE_RESPONSE -> HttpStatus.BAD_GATEWAY;
            case SERVICE_UNAVAILABLE, PERSISTENCE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case SERVICE_TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
        };
        return ResponseEntity.status(status).body(new ErrorResponse(exception.code().name(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> invalidRequest(MethodArgumentNotValidException exception) {
        String field = exception.getBindingResult().getFieldErrors().getFirst().getField();
        ErrorResponse error = switch (field) {
            case "name" -> new ErrorResponse("INVALID_NAME", "Nome inválido");
            case "cpf" -> new ErrorResponse("INVALID_CPF", "CPF inválido");
            case "zipCode" -> new ErrorResponse("INVALID_ZIP_CODE", "Endereço não encontrado");
            default -> new ErrorResponse("INVALID_REQUEST", "Requisição inválida");
        };
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> malformedRequest(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_REQUEST", "Requisição inválida"));
    }
}
