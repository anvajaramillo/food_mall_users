package com.food.mall.users.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Datos para crear un usuario")
public record UserRequestDto(

        @Schema(example = "Ana")
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @Schema(example = "Gómez")
        @NotBlank(message = "El apellido es obligatorio")
        String lastName,

        @Schema(example = "1036654321")
        @NotBlank(message = "El documento es obligatorio")
        @Pattern(regexp = "^\\d+$", message = "El documento debe ser únicamente numérico")
        String documentId,

        @Schema(example = "+573005698325")
        @NotBlank(message = "El celular es obligatorio")
        @Size(max = 13, message = "El celular debe tener máximo 13 caracteres")
        @Pattern(regexp = "^\\+?\\d{1,12}$", message = "El celular debe tener máximo 13 caracteres: números y un + inicial opcional")
        String phoneNumber,

        @Schema(example = "1995-08-20")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate birthday,

        @Schema(example = "ana.gomez@mail.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(regexp = "^[A-Za-z0-9._%+-]++@(?:[A-Za-z0-9-]++\\.)++[A-Za-z]{2,}+$",
                message = "El correo no tiene un formato válido")
        String email,

        @Schema(example = "MiClave123", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "La clave es obligatoria")
        String password
) {}
