package com.food.mall.users.infrastructure.exceptionhandler;

import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ControllerAdvisor {

    private static final String VALIDATION_ERROR_MESSAGE = "La solicitud tiene datos inválidos";
    private static final String MALFORMED_REQUEST_MESSAGE = "El cuerpo de la solicitud no es válido o tiene un formato incorrecto";
    private static final String DATA_CONFLICT_MESSAGE = "Ya existe un registro con esos datos";
    private static final String INTERNAL_ERROR_MESSAGE = "Ocurrió un error inesperado";

    // 400: fallan las anotaciones Jakarta del DTO (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, VALIDATION_ERROR_MESSAGE, errors);
    }

    // 400: JSON mal formado o fecha con formato incorrecto (ej. "20-08-1995")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST_MESSAGE, Map.of());
    }

    // 400: regla de negocio, el propietario debe ser mayor de edad
    @ExceptionHandler(InvalidAgeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAge(InvalidAgeException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    // 500: el rol debería existir siempre en BD; si no está, es un problema de datos del servidor
    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRoleNotFound(RoleNotFoundException ex) {
        log.error("Rol no encontrado en base de datos", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), Map.of());
    }

    // 409: violación de UNIQUE (ej. correo duplicado, si agregas la constraint)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        return build(HttpStatus.CONFLICT, DATA_CONFLICT_MESSAGE, Map.of());
    }

    // 500: cualquier otra cosa, sin exponer detalles internos al cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Error no controlado", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR_MESSAGE, Map.of());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, Map<String, String> errors) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), message, errors));
    }
}
