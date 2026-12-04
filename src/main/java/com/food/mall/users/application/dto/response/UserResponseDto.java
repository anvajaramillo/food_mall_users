package com.food.mall.users.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Usuario registrado")
public record UserResponseDto(

        @Schema(example = "1")
        Long id,

        @Schema(example = "Ana")
        String name,

        @Schema(example = "Gómez")
        String lastName,

        @Schema(example = "1036654321")
        String documentId,

        @Schema(example = "+573005698325")
        String phoneNumber,

        @Schema(example = "1995-08-20")
        LocalDate birthday,

        @Schema(example = "ana.gomez@mail.com")
        String email,

        @Schema(example = "propietario")
        String role
) {}
