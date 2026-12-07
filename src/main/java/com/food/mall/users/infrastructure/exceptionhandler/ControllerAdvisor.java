package com.food.mall.users.infrastructure.exceptionhandler;

import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.exception.InvalidCredentialsException;
import com.food.mall.users.domain.exception.RequiredFieldException;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.exception.UserNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ControllerAdvisor {

    private static final String VALIDATION_ERROR_MESSAGE = "La solicitud tiene datos inválidos";
    private static final String MALFORMED_REQUEST_MESSAGE = "El cuerpo de la solicitud no es válido o tiene un formato incorrecto";
    private static final String DATA_CONFLICT_MESSAGE = "Ya existe un registro con esos datos";
    private static final String INTERNAL_ERROR_MESSAGE = "Ocurrió un error inesperado";
    private static final String INVALID_PARAMETER_MESSAGE = "El parámetro '%s' no tiene un formato válido";
    private static final String FORBIDDEN_MESSAGE = "No tienes permisos para realizar esta acción";

    @ExceptionHandler(RequiredFieldException.class)
    public ResponseEntity<ErrorResponse> handleRequiredField(RequiredFieldException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    // 400: URL parameter with the wrong type (e.g. /users/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, INVALID_PARAMETER_MESSAGE.formatted(ex.getName()), Map.of());
    }

    // 400: Jakarta annotations on the DTO failed (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, VALIDATION_ERROR_MESSAGE, errors);
    }

    // 400: malformed JSON or wrong date format (e.g. "20-08-1995")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST_MESSAGE, Map.of());
    }

    // 400: business rule, the owner must be an adult
    @ExceptionHandler(InvalidAgeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAge(InvalidAgeException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    // 401: wrong email or password on login
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), Map.of());
    }

    // 403: authenticated user without the role required by @PreAuthorize
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, FORBIDDEN_MESSAGE, Map.of());
    }

    // 500: the role should always exist in the DB; if missing, it is a server data problem
    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRoleNotFound(RoleNotFoundException ex) {
        log.error("Rol no encontrado en base de datos", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        log.error("Usuario no encontrado en base de datos", ex);
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    // 409: UNIQUE constraint violation (e.g. duplicated email)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        return build(HttpStatus.CONFLICT, DATA_CONFLICT_MESSAGE, Map.of());
    }

    // 500: anything else, without exposing internal details to the client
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