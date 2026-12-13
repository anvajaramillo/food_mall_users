package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.application.handler.IUserHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
            description = "Crea una cuenta con rol propietario. Solo un administrador puede hacerlo. El usuario debe ser mayor de edad.")
    @ApiResponse(responseCode = "201", description = "Propietario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o menor de edad")
    @ApiResponse(responseCode = "401", description = "No hay sesión iniciada o el token no es válido")
    @ApiResponse(responseCode = "403", description = "El usuario no es administrador")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    @PostMapping("/roles/owner")
    public ResponseEntity<UserResponseDto> createOwner(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createOwner(userRequestDto));
    }

    @Operation(summary = "Crear empleado",
            description = "Crea una cuenta con rol empleado. Solo un propietario puede hacerlo.")
    @ApiResponse(responseCode = "201", description = "Empleado creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "No hay sesión iniciada o el token no es válido")
    @ApiResponse(responseCode = "403", description = "El usuario no es propietario")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/roles/employee")
    public ResponseEntity<UserResponseDto> createEmployee(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createEmployee(userRequestDto));
    }

    // public endpoint: @SecurityRequirements() removes the lock icon in Swagger
    @SecurityRequirements
    @Operation(summary = "Crear cliente",
            description = "Registro abierto: cualquier persona puede crear su cuenta de cliente sin iniciar sesión.")
    @ApiResponse(responseCode = "201", description = "Cliente creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    @PostMapping("/roles/client")
    public ResponseEntity<UserResponseDto> createClient(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createClient(userRequestDto));
    }

    @Operation(summary = "Buscar usuario por id",
            description = "Devuelve los datos del usuario y su rol. Lo usa Plazoleta para validar el propietario.")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "400", description = "El id no es un número válido")
    @ApiResponse(responseCode = "401", description = "No hay sesión iniciada o el token no es válido")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> findUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userHandler.findUserById(id));
    }
}