package com.food.mall.users.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesión")
public record LoginRequestDto(

        @Schema(example = "ana.gomez@mail.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(regexp = "^[A-Za-z0-9._%+-]++@(?:[A-Za-z0-9-]++\\.)++[A-Za-z]{2,}+$",
                message = "El correo no tiene un formato válido")
        String email,

        @Schema(example = "MiClave123", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "La clave es obligatoria")
        String password
) {}