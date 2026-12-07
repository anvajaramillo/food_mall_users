package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.dto.request.LoginRequestDto;
import com.food.mall.users.application.dto.response.LoginResponseDto;
import com.food.mall.users.application.handler.IAuthHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión con correo y clave")
public class AuthRestController {

    private final IAuthHandler authHandler;

    // public endpoint: @SecurityRequirements() removes the lock icon in Swagger
    @SecurityRequirements()
    @Operation(summary = "Iniciar sesión", description = "Devuelve un JWT con el id y el rol del usuario.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Correo o clave incorrectos")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authHandler.login(request));
    }
}