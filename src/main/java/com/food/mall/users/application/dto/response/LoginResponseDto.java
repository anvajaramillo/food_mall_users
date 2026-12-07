package com.food.mall.users.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acceso generado al iniciar sesión")
public record LoginResponseDto(

        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...")
        String token
) {}