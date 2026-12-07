package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.handler.IUserHandler;
import com.food.mall.users.domain.exception.RequiredFieldException;
import com.food.mall.users.infrastructure.out.jpa.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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

import static org.hamcrest.Matchers.oneOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    private static final String PHONE_SIZE_MESSAGE = "El celular debe tener máximo 13 caracteres";
    private static final String PHONE_PATTERN_MESSAGE =
            "El celular debe tener máximo 13 caracteres: números y un + inicial opcional";
    private static final String PHONE_ERROR_PATH = "$.errors.phoneNumber";

    private static final String FIND_USER_BY_ID_URL = "/api/v1/users/{id}";
    private static final Long EXISTING_USER_ID = 1L;
    private static final Long NON_EXISTENT_USER_ID = 999L;
    private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado";
    private static final String INVALID_ID_MESSAGE = "El parámetro 'id' no tiene un formato válido";
    private static final String CREATE_EMPLOYEE_URL = "/api/v1/users/employee";
    private static final String BIRTHDAY_REQUIRED_MESSAGE = "la fecha de nacimiento es obligatoria para el propietario";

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

    @ParameterizedTest
    @ValueSource(strings = {
            "+573005698325",   // 13 caracteres con + (límite)
            "3005698325",      // sin +
            "123456789012",    // 12 dígitos sin + (límite sin +)
            "+1",              // mínimo con +
            "7"                // mínimo sin +
    })
    void createOwnerShouldReturnCreatedWhenPhoneNumberIsValid(String phoneNumber) throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenReturn(UserResponseDtoTestBuilder.anOwnerResponse().build());

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withPhoneNumber(phoneNumber).toJson())
                .andExpect(status().isCreated());

        verify(userHandler).createOwner(any(UserRequestDto.class));
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenPhoneNumberIsLongerThan13Characters() throws Exception {
        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withPhoneNumber("+57300569832512").toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(PHONE_ERROR_PATH).value(oneOf(PHONE_SIZE_MESSAGE, PHONE_PATTERN_MESSAGE)));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenPhoneNumberHas13DigitsWithoutPlus() throws Exception {
        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withPhoneNumber("1234567890123").toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(PHONE_ERROR_PATH).value(PHONE_PATTERN_MESSAGE));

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

    @Test
    void createOwnerShouldReturnBadRequestWhenBirthdayIsMissing() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new RequiredFieldException(BIRTHDAY_REQUIRED_MESSAGE));

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withBirthday(null).toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(BIRTHDAY_REQUIRED_MESSAGE));
    }

    private ResultActions performCreateOwner(String body) throws Exception {
        return mockMvc.perform(post(CREATE_OWNER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void findUserByIdShouldReturnOkWithUser() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.anOwnerResponse().build();
        when(userHandler.findUserById(EXISTING_USER_ID)).thenReturn(response);

        performFindUserById(EXISTING_USER_ID)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.name").value(response.name()))
                .andExpect(jsonPath("$.lastName").value(response.lastName()))
                .andExpect(jsonPath("$.documentId").value(response.documentId()))
                .andExpect(jsonPath("$.phoneNumber").value(response.phoneNumber()))
                .andExpect(jsonPath("$.birthday").value(response.birthday().toString()))
                .andExpect(jsonPath("$.email").value(response.email()))
                .andExpect(jsonPath("$.role").value(response.role()))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userHandler).findUserById(EXISTING_USER_ID);
    }

    @Test
    void findUserByIdShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        when(userHandler.findUserById(NON_EXISTENT_USER_ID))
                .thenThrow(new UserNotFoundException(USER_NOT_FOUND_MESSAGE));

        performFindUserById(NON_EXISTENT_USER_ID)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(USER_NOT_FOUND_MESSAGE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", "1a"})
    void findUserByIdShouldReturnBadRequestWhenIdIsNotNumeric(String invalidId) throws Exception {
        performFindUserById(invalidId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(INVALID_ID_MESSAGE));

        // the request must be rejected before reaching the handler
        verify(userHandler, never()).findUserById(anyLong());
    }

    private ResultActions performFindUserById(Object id) throws Exception {
        return mockMvc.perform(get(FIND_USER_BY_ID_URL, id)
                .accept(MediaType.APPLICATION_JSON));
    }

    @Test
    void createEmployeeShouldReturnCreated() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.anEmployeeResponse().build();
        when(userHandler.createEmployee(any(UserRequestDto.class))).thenReturn(response);

        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.email").value(response.email()))
                .andExpect(jsonPath("$.role").value(response.role()))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userHandler).createEmployee(any(UserRequestDto.class));
        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createEmployeeShouldReturnCreatedWhenBirthdayIsMissing() throws Exception {
        when(userHandler.createEmployee(any(UserRequestDto.class)))
                .thenReturn(UserResponseDtoTestBuilder.anEmployeeResponse().build());

        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().withBirthday(null).toJson())
                .andExpect(status().isCreated());
    }

    @Test
    void createEmployeeShouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        performCreateEmployee(UserRequestDtoTestBuilder.anInvalidRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.documentId").exists())
                .andExpect(jsonPath("$.errors.phoneNumber").exists())
                .andExpect(jsonPath("$.errors.email").exists());

        verify(userHandler, never()).createEmployee(any());
    }

    @Test
    void createEmployeeShouldReturnConflictWhenDataIsDuplicated() throws Exception {
        when(userHandler.createEmployee(any(UserRequestDto.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(DATA_CONFLICT_MESSAGE));
    }

    private ResultActions performCreateEmployee(String body) throws Exception {
        return mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
