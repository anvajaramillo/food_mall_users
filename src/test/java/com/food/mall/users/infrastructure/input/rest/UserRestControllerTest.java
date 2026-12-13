package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.dto.builder.UserRequestDtoTestBuilder;
import com.food.mall.users.application.dto.builder.UserResponseDtoTestBuilder;
import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.application.handler.IUserHandler;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.exception.RequiredFieldException;
import com.food.mall.users.domain.model.Role;
import com.food.mall.users.infrastructure.configuration.security.SecurityConfig;
import com.food.mall.users.infrastructure.exceptionhandler.SecurityErrorHandler;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.oneOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRestController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
// default user for every test: an administrator; employee tests override it with OWNER
@WithMockUser(roles = UserRestControllerTest.ADMINISTRATOR)
class UserRestControllerTest {

    // roles used in @WithMockUser (annotations need compile-time constants)
    static final String ADMINISTRATOR = "ADMINISTRATOR";
    static final String OWNER = "OWNER";
    private static final String MOCK_USERNAME = "user";

    // urls
    private static final String CREATE_OWNER_URL = "/api/v1/users/roles/owner";
    private static final String CREATE_EMPLOYEE_URL = "/api/v1/users/roles/employee";
    private static final String CREATE_CLIENT_URL = "/api/v1/users/roles/client";
    private static final String FIND_USER_BY_ID_URL = "/api/v1/users/{id}";

    // ids and request values
    private static final Long EXISTING_USER_ID = 1L;
    private static final Long NON_EXISTENT_USER_ID = 999L;
    private static final String PHONE_LONGER_THAN_13 = "+57300569832512";
    private static final String PHONE_13_DIGITS_WITHOUT_PLUS = "1234567890123";
    private static final String DUPLICATE_KEY = "duplicate key";
    private static final String MALFORMED_JSON = """
            { "name": "Ana", "birthday": "20-08-1995"
            """;

    // messages
    private static final String VALIDATION_ERROR_MESSAGE = "La solicitud tiene datos inválidos";
    private static final String MALFORMED_REQUEST_MESSAGE = "El cuerpo de la solicitud no es válido o tiene un formato incorrecto";
    private static final String DATA_CONFLICT_MESSAGE = "Ya existe un registro con esos datos";
    private static final String INVALID_AGE_MESSAGE = "el propietario debe ser mayor de edad";
    private static final String BIRTHDAY_REQUIRED_MESSAGE = "la fecha de nacimiento es obligatoria para el propietario";
    private static final String ROLE_NOT_FOUND_MESSAGE = "Role no encontrado";
    private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado";
    private static final String INVALID_ID_MESSAGE = "El parámetro 'id' no tiene un formato válido";
    private static final String DOCUMENT_NUMERIC_MESSAGE = "El documento debe ser únicamente numérico";
    private static final String EMAIL_FORMAT_MESSAGE = "El correo no tiene un formato válido";
    private static final String EMAIL_REQUIRED_MESSAGE = "El correo es obligatorio";
    private static final String PASSWORD_REQUIRED_MESSAGE = "La clave es obligatoria";
    private static final String PHONE_SIZE_MESSAGE = "El celular debe tener máximo 13 caracteres";
    private static final String PHONE_PATTERN_MESSAGE =
            "El celular debe tener máximo 13 caracteres: números y un + inicial opcional";
    private static final String UNAUTHORIZED_MESSAGE = "Debes iniciar sesión para acceder a este recurso";
    private static final String FORBIDDEN_MESSAGE = "No tienes permisos para realizar esta acción";

    // json paths
    private static final String STATUS_PATH = "$.status";
    private static final String MESSAGE_PATH = "$.message";
    private static final String ID_PATH = "$.id";
    private static final String NAME_PATH = "$.name";
    private static final String LAST_NAME_PATH = "$.lastName";
    private static final String DOCUMENT_ID_PATH = "$.documentId";
    private static final String PHONE_NUMBER_PATH = "$.phoneNumber";
    private static final String BIRTHDAY_PATH = "$.birthday";
    private static final String EMAIL_PATH = "$.email";
    private static final String ROLE_PATH = "$.role";
    private static final String PASSWORD_PATH = "$.password";
    private static final String NAME_ERROR_PATH = "$.errors.name";
    private static final String DOCUMENT_ID_ERROR_PATH = "$.errors.documentId";
    private static final String PHONE_ERROR_PATH = "$.errors.phoneNumber";
    private static final String EMAIL_ERROR_PATH = "$.errors.email";
    private static final String PASSWORD_ERROR_PATH = "$.errors.password";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private IUserHandler userHandler;
    // required by the resource server configured in SecurityConfig
    @MockitoBean
    private JwtDecoder jwtDecoder;

    // ---------- create owner ----------

    @Test
    void createOwnerShouldReturnCreated() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.anOwnerResponse().build();
        when(userHandler.createOwner(any(UserRequestDto.class))).thenReturn(response);

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isCreated())
                .andExpect(jsonPath(ID_PATH).value(response.id()))
                .andExpect(jsonPath(NAME_PATH).value(response.name()))
                .andExpect(jsonPath(LAST_NAME_PATH).value(response.lastName()))
                .andExpect(jsonPath(DOCUMENT_ID_PATH).value(response.documentId()))
                .andExpect(jsonPath(PHONE_NUMBER_PATH).value(response.phoneNumber()))
                .andExpect(jsonPath(BIRTHDAY_PATH).value(response.birthday().toString()))
                .andExpect(jsonPath(EMAIL_PATH).value(response.email()))
                .andExpect(jsonPath(ROLE_PATH).value(response.role()))
                .andExpect(jsonPath(PASSWORD_PATH).doesNotExist());

        verify(userHandler).createOwner(any(UserRequestDto.class));
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        performCreateOwner(UserRequestDtoTestBuilder.anInvalidRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(STATUS_PATH).value(400))
                .andExpect(jsonPath(MESSAGE_PATH).value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath(NAME_ERROR_PATH).exists())
                .andExpect(jsonPath(DOCUMENT_ID_ERROR_PATH).value(DOCUMENT_NUMERIC_MESSAGE))
                .andExpect(jsonPath(PHONE_ERROR_PATH).exists())
                .andExpect(jsonPath(EMAIL_ERROR_PATH).value(EMAIL_FORMAT_MESSAGE));

        verify(userHandler, never()).createOwner(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "+573005698325",   // 13 characters with + (limit)
            "3005698325",      // without +
            "123456789012",    // 12 digits without + (limit without +)
            "+1",              // minimum with +
            "7"                // minimum without +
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
        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withPhoneNumber(PHONE_LONGER_THAN_13).toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(PHONE_ERROR_PATH).value(oneOf(PHONE_SIZE_MESSAGE, PHONE_PATTERN_MESSAGE)));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenPhoneNumberHas13DigitsWithoutPlus() throws Exception {
        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withPhoneNumber(PHONE_13_DIGITS_WITHOUT_PLUS).toJson())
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
                .andExpect(jsonPath(EMAIL_ERROR_PATH).value(EMAIL_REQUIRED_MESSAGE))
                .andExpect(jsonPath(PASSWORD_ERROR_PATH).value(PASSWORD_REQUIRED_MESSAGE));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        performCreateOwner(MALFORMED_JSON)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(MALFORMED_REQUEST_MESSAGE));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenUserIsUnderage() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new InvalidAgeException(INVALID_AGE_MESSAGE));

        performCreateOwner(UserRequestDtoTestBuilder.anUnderageOwnerRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(INVALID_AGE_MESSAGE));
    }

    @Test
    void createOwnerShouldReturnConflictWhenDataIsDuplicated() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new DataIntegrityViolationException(DUPLICATE_KEY));

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isConflict())
                .andExpect(jsonPath(MESSAGE_PATH).value(DATA_CONFLICT_MESSAGE));
    }

    @Test
    void createOwnerShouldReturnInternalErrorWhenRoleIsMissing() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new RoleNotFoundException(ROLE_NOT_FOUND_MESSAGE));

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath(MESSAGE_PATH).value(ROLE_NOT_FOUND_MESSAGE));
    }

    @Test
    void createOwnerShouldReturnBadRequestWhenBirthdayIsMissing() throws Exception {
        when(userHandler.createOwner(any(UserRequestDto.class)))
                .thenThrow(new RequiredFieldException(BIRTHDAY_REQUIRED_MESSAGE));

        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().withBirthday(null).toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(STATUS_PATH).value(400))
                .andExpect(jsonPath(MESSAGE_PATH).value(BIRTHDAY_REQUIRED_MESSAGE));
    }

    // ---------- create employee ----------

    @Test
    @WithMockUser(roles = OWNER)
    void createEmployeeShouldReturnCreated() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.anEmployeeResponse().build();
        when(userHandler.createEmployee(any(UserRequestDto.class))).thenReturn(response);

        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isCreated())
                .andExpect(jsonPath(ID_PATH).value(response.id()))
                .andExpect(jsonPath(EMAIL_PATH).value(response.email()))
                .andExpect(jsonPath(ROLE_PATH).value(response.role()))
                .andExpect(jsonPath(PASSWORD_PATH).doesNotExist());

        verify(userHandler).createEmployee(any(UserRequestDto.class));
        verify(userHandler, never()).createOwner(any());
    }

    @Test
    @WithMockUser(roles = OWNER)
    void createEmployeeShouldReturnCreatedWhenBirthdayIsMissing() throws Exception {
        when(userHandler.createEmployee(any(UserRequestDto.class)))
                .thenReturn(UserResponseDtoTestBuilder.anEmployeeResponse().build());

        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().withBirthday(null).toJson())
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = OWNER)
    void createEmployeeShouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        performCreateEmployee(UserRequestDtoTestBuilder.anInvalidRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath(NAME_ERROR_PATH).exists())
                .andExpect(jsonPath(DOCUMENT_ID_ERROR_PATH).exists())
                .andExpect(jsonPath(PHONE_ERROR_PATH).exists())
                .andExpect(jsonPath(EMAIL_ERROR_PATH).exists());

        verify(userHandler, never()).createEmployee(any());
    }

    @Test
    @WithMockUser(roles = OWNER)
    void createEmployeeShouldReturnConflictWhenDataIsDuplicated() throws Exception {
        when(userHandler.createEmployee(any(UserRequestDto.class)))
                .thenThrow(new DataIntegrityViolationException(DUPLICATE_KEY));

        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isConflict())
                .andExpect(jsonPath(MESSAGE_PATH).value(DATA_CONFLICT_MESSAGE));
    }

    // ---------- find user by id ----------

    @Test
    void findUserByIdShouldReturnOkWithUser() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.anOwnerResponse().build();
        when(userHandler.findUserById(EXISTING_USER_ID)).thenReturn(response);

        performFindUserById(EXISTING_USER_ID)
                .andExpect(status().isOk())
                .andExpect(jsonPath(ID_PATH).value(response.id()))
                .andExpect(jsonPath(NAME_PATH).value(response.name()))
                .andExpect(jsonPath(LAST_NAME_PATH).value(response.lastName()))
                .andExpect(jsonPath(DOCUMENT_ID_PATH).value(response.documentId()))
                .andExpect(jsonPath(PHONE_NUMBER_PATH).value(response.phoneNumber()))
                .andExpect(jsonPath(BIRTHDAY_PATH).value(response.birthday().toString()))
                .andExpect(jsonPath(EMAIL_PATH).value(response.email()))
                .andExpect(jsonPath(ROLE_PATH).value(response.role()))
                .andExpect(jsonPath(PASSWORD_PATH).doesNotExist());

        verify(userHandler).findUserById(EXISTING_USER_ID);
    }

    @Test
    void findUserByIdShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        when(userHandler.findUserById(NON_EXISTENT_USER_ID))
                .thenThrow(new UserNotFoundException(USER_NOT_FOUND_MESSAGE));

        performFindUserById(NON_EXISTENT_USER_ID)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath(STATUS_PATH).value(404))
                .andExpect(jsonPath(MESSAGE_PATH).value(USER_NOT_FOUND_MESSAGE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", "1a"})
    void findUserByIdShouldReturnBadRequestWhenIdIsNotNumeric(String invalidId) throws Exception {
        performFindUserById(invalidId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(STATUS_PATH).value(400))
                .andExpect(jsonPath(MESSAGE_PATH).value(INVALID_ID_MESSAGE));

        // the request must be rejected before reaching the handler
        verify(userHandler, never()).findUserById(anyLong());
    }

    // ---------- security ----------

    @Test
    @WithAnonymousUser
    void createOwnerShouldReturnUnauthorizedWhenThereIsNoToken() throws Exception {
        performCreateOwner(UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath(STATUS_PATH).value(401))
                .andExpect(jsonPath(MESSAGE_PATH).value(UNAUTHORIZED_MESSAGE));

        verify(userHandler, never()).createOwner(any());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = ADMINISTRATOR, mode = EnumSource.Mode.EXCLUDE)
    void createOwnerShouldReturnForbiddenWhenUserIsNotAdministrator(Role role) throws Exception {
        performCreateOwnerAs(role, UserRequestDtoTestBuilder.anOwnerRequest().toJson())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath(STATUS_PATH).value(403))
                .andExpect(jsonPath(MESSAGE_PATH).value(FORBIDDEN_MESSAGE));

        verify(userHandler, never()).createOwner(any());
    }

    @Test
    @WithAnonymousUser
    void createEmployeeShouldReturnUnauthorizedWhenThereIsNoToken() throws Exception {
        performCreateEmployee(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath(MESSAGE_PATH).value(UNAUTHORIZED_MESSAGE));

        verify(userHandler, never()).createEmployee(any());
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = OWNER, mode = EnumSource.Mode.EXCLUDE)
    void createEmployeeShouldReturnForbiddenWhenUserIsNotOwner(Role role) throws Exception {
        performCreateEmployeeAs(role, UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath(MESSAGE_PATH).value(FORBIDDEN_MESSAGE));

        verify(userHandler, never()).createEmployee(any());
    }

    @Test
    @WithAnonymousUser
    void findUserByIdShouldReturnUnauthorizedWhenThereIsNoToken() throws Exception {
        performFindUserById(EXISTING_USER_ID)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath(MESSAGE_PATH).value(UNAUTHORIZED_MESSAGE));

        verify(userHandler, never()).findUserById(anyLong());
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void findUserByIdShouldReturnOkForAnyAuthenticatedRole(Role role) throws Exception {
        when(userHandler.findUserById(EXISTING_USER_ID))
                .thenReturn(UserResponseDtoTestBuilder.anOwnerResponse().build());

        mockMvc.perform(get(FIND_USER_BY_ID_URL, EXISTING_USER_ID)
                        .with(user(MOCK_USERNAME).roles(role.name()))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void createClientShouldReturnCreatedWithoutToken() throws Exception {
        UserResponseDto response = UserResponseDtoTestBuilder.aClientResponse().build();
        when(userHandler.createClient(any(UserRequestDto.class))).thenReturn(response);

        performCreateClient(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isCreated())
                .andExpect(jsonPath(ID_PATH).value(response.id()))
                .andExpect(jsonPath(EMAIL_PATH).value(response.email()))
                .andExpect(jsonPath(ROLE_PATH).value(response.role()))
                .andExpect(jsonPath(PASSWORD_PATH).doesNotExist());

        verify(userHandler).createClient(any(UserRequestDto.class));
        verify(userHandler, never()).createOwner(any());
        verify(userHandler, never()).createEmployee(any());
    }

    @Test
    @WithAnonymousUser
    void createClientShouldReturnCreatedWhenBirthdayIsMissing() throws Exception {
        when(userHandler.createClient(any(UserRequestDto.class)))
                .thenReturn(UserResponseDtoTestBuilder.aClientResponse().build());

        performCreateClient(UserRequestDtoTestBuilder.aUserRequest().withBirthday(null).toJson())
                .andExpect(status().isCreated());
    }

    @Test
    @WithAnonymousUser
    void createClientShouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        performCreateClient(UserRequestDtoTestBuilder.anInvalidRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath(NAME_ERROR_PATH).exists())
                .andExpect(jsonPath(DOCUMENT_ID_ERROR_PATH).exists())
                .andExpect(jsonPath(PHONE_ERROR_PATH).exists())
                .andExpect(jsonPath(EMAIL_ERROR_PATH).exists());

        verify(userHandler, never()).createClient(any());
    }

    @Test
    @WithAnonymousUser
    void createClientShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        performCreateClient(MALFORMED_JSON)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(MALFORMED_REQUEST_MESSAGE));

        verify(userHandler, never()).createClient(any());
    }

    @Test
    @WithAnonymousUser
    void createClientShouldReturnConflictWhenDataIsDuplicated() throws Exception {
        when(userHandler.createClient(any(UserRequestDto.class)))
                .thenThrow(new DataIntegrityViolationException(DUPLICATE_KEY));

        performCreateClient(UserRequestDtoTestBuilder.aUserRequest().toJson())
                .andExpect(status().isConflict())
                .andExpect(jsonPath(MESSAGE_PATH).value(DATA_CONFLICT_MESSAGE));
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void createClientShouldReturnCreatedForAnyAuthenticatedRole(Role role) throws Exception {
        when(userHandler.createClient(any(UserRequestDto.class)))
                .thenReturn(UserResponseDtoTestBuilder.aClientResponse().build());

        mockMvc.perform(post(CREATE_CLIENT_URL)
                        .with(user(MOCK_USERNAME).roles(role.name()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UserRequestDtoTestBuilder.aUserRequest().toJson()))
                .andExpect(status().isCreated());
    }

    // ---------- helpers ----------

    private ResultActions performCreateOwner(String body) throws Exception {
        return mockMvc.perform(post(CREATE_OWNER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions performCreateEmployee(String body) throws Exception {
        return mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions performFindUserById(Object id) throws Exception {
        return mockMvc.perform(get(FIND_USER_BY_ID_URL, id)
                .accept(MediaType.APPLICATION_JSON));
    }

    // parameterized tests cannot change @WithMockUser per case, so the user is set on the request
    private ResultActions performCreateOwnerAs(Role role, String body) throws Exception {
        return mockMvc.perform(post(CREATE_OWNER_URL)
                .with(user(MOCK_USERNAME).roles(role.name()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions performCreateEmployeeAs(Role role, String body) throws Exception {
        return mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                .with(user(MOCK_USERNAME).roles(role.name()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions performCreateClient(String body) throws Exception {
        return mockMvc.perform(post(CREATE_CLIENT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}