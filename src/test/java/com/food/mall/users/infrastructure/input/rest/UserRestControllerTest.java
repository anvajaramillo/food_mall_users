package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.handler.impl.IUserHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.food.mall.users.application.dto.builder.UserRequestDtoTestBuilder;
import com.food.mall.users.application.dto.builder.UserResponseDtoTestBuilder;
import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRestController.class)
class UserRestControllerTest {

    private static final String CREATE_OWNER_URL = "/api/v1/users/owner";

    private static final String VALIDATION_ERROR_MESSAGE = "La solicitud tiene datos inválidos";
    private static final String MALFORMED_REQUEST_MESSAGE = "El cuerpo de la solicitud no es válido o tiene un formato incorrecto";
    private static final String DATA_CONFLICT_MESSAGE = "Ya existe un registro con esos datos";
    private static final String INVALID_AGE_MESSAGE = "el propietario debe ser mayor de edad";
    private static final String ROLE_NOT_FOUND_MESSAGE = "Role no encontrado";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private IUserHandler userHandler;

    @Test
    void createOwnerShouldReturnCreated() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.anOwnerResponse().build();
        when(userHandler.createOwner(any(UserRequestDto.class))).thenReturn(response);

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.name").value(response.name()))
                .andExpect(jsonPath("$.lastName").value(response.lastName()))
                .andExpect(jsonPath("$.documentId").value(response.documentId()))
                .andExpect(jsonPath("$.phoneNumber").value(response.phoneNumber()))
                .andExpect(jsonPath("$.birthday").value(response.birthday().toString()))
                .andExpect(jsonPath("$.email").value(response.email()))
                .andExpect(jsonPath("$.role").value(response.role()))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userHandler).createOwner(any(UserRequestDto.class));
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        performCreateOwner(UserRequestDtoTestBuilder.anInvalidRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.documentId").value("El documento debe ser únicamente numérico"))
                .andExpect(jsonPath("$.errors.phoneNumber").exists())
                .andExpect(jsonPath("$.errors.email").value("El correo no tiene un formato válido"));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        String requestJson = UserRequestDtoTestBuilder.anOwnerRequest()
                .withEmail(null)
                .withPassword(null)
                .toJson();

        performCreateOwner(requestJson)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("El correo es obligatorio"))
                .andExpect(jsonPath("$.errors.password").value("La clave es obligatoria"));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        String malformedJson = """
                { "name": "Ana", "birthday": "20-08-1995"
                """;

        performCreateOwner(malformedJson)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(MALFORMED_REQUEST_MESSAGE));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenUserIsUnderage() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new InvalidAgeException(INVALID_AGE_MESSAGE));

        performCreateOwner(UserRequestDtoTestBuilder.anUnderageOwnerRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(INVALID_AGE_MESSAGE));
    }

    @Test
    void createOwnerShouldReturnConflictWhenDataIsDuplicated() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(DATA_CONFLICT_MESSAGE));
    }

    @Test
    void createOwnerShouldReturnInternalErrorWhenRoleIsMissing() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new RoleNotFoundException(ROLE_NOT_FOUND_MESSAGE));

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value(ROLE_NOT_FOUND_MESSAGE));
    }

    private ResultActions performCreateOwner(String body) throws Exception {
        return mockMvc.perform(post(CREATE_OWNER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
