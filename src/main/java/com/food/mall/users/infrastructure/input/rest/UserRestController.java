package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.application.handler.impl.IUserHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@AllArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios de la plazoleta")
public class UserRestController {

    private final IUserHandler userHandler;

    @Operation(summary = "Crear propietario",
            description = "Crea una cuenta con rol propietario. El usuario debe ser mayor de edad.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Propietario creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o menor de edad")
    })
    @PostMapping("/owner")
    public ResponseEntity<UserResponseDto> createOwner(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createOwner(userRequestDto));
    }
}
