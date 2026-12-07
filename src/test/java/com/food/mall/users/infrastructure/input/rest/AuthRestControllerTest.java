package com.food.mall.users.infrastructure.input.rest;

import com.food.mall.users.application.dto.builder.LoginRequestDtoTestBuilder;
import com.food.mall.users.application.dto.builder.LoginResponseDtoTestBuilder;
import com.food.mall.users.application.dto.request.LoginRequestDto;
import com.food.mall.users.application.handler.IAuthHandler;
import com.food.mall.users.domain.exception.InvalidCredentialsException;
import com.food.mall.users.infrastructure.configuration.security.SecurityConfig;
import com.food.mall.users.infrastructure.exceptionhandler.SecurityErrorHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthRestController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class AuthRestControllerTest {

    private static final String LOGIN_URL = "/api/v1/auth/login";

    private static final String INVALID_CREDENTIALS_MESSAGE = "Correo o clave incorrectos";
    private static final String VALIDATION_ERROR_MESSAGE = "La solicitud tiene datos inválidos";
    private static final String MALFORMED_REQUEST_MESSAGE = "El cuerpo de la solicitud no es válido o tiene un formato incorrecto";
    private static final String EMAIL_REQUIRED_MESSAGE = "El correo es obligatorio";
    private static final String EMAIL_FORMAT_MESSAGE = "El correo no tiene un formato válido";
    private static final String PASSWORD_REQUIRED_MESSAGE = "La clave es obligatoria";

    private static final String WRONG_PASSWORD = "OtraClave456";
    private static final String MALFORMED_JSON = "{ \"email\": ";

    private static final String TOKEN_PATH = "$.token";
    private static final String STATUS_PATH = "$.status";
    private static final String MESSAGE_PATH = "$.message";
    private static final String EMAIL_ERROR_PATH = "$.errors.email";
    private static final String PASSWORD_ERROR_PATH = "$.errors.password";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private IAuthHandler authHandler;
    // required by the resource server configured in SecurityConfig
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void loginShouldReturnOkWithTokenWithoutAuthentication() throws Exception {
        when(authHandler.login(any(LoginRequestDto.class)))
                .thenReturn(LoginResponseDtoTestBuilder.aLoginResponse().build());

        // no Authorization header: login must be public
        performLogin(LoginRequestDtoTestBuilder.aLoginRequest().toJson())
                .andExpect(status().isOk())
                .andExpect(jsonPath(TOKEN_PATH).value(LoginResponseDtoTestBuilder.TOKEN));

        verify(authHandler).login(any(LoginRequestDto.class));
    }

    @Test
    void loginShouldReturnUnauthorizedWhenCredentialsAreInvalid() throws Exception {
        when(authHandler.login(any(LoginRequestDto.class)))
                .thenThrow(new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE));

        performLogin(LoginRequestDtoTestBuilder.aLoginRequest().withPassword(WRONG_PASSWORD).toJson())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath(STATUS_PATH).value(401))
                .andExpect(jsonPath(MESSAGE_PATH).value(INVALID_CREDENTIALS_MESSAGE))
                .andExpect(jsonPath(TOKEN_PATH).doesNotExist());
    }

    @Test
    void loginShouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        performLogin(LoginRequestDtoTestBuilder.anInvalidLoginRequest().toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath(EMAIL_ERROR_PATH).value(EMAIL_FORMAT_MESSAGE))
                .andExpect(jsonPath(PASSWORD_ERROR_PATH).value(PASSWORD_REQUIRED_MESSAGE));

        verify(authHandler, never()).login(any());
    }

    @Test
    void loginShouldReturnBadRequestWhenFieldsAreMissing() throws Exception {
        performLogin(LoginRequestDtoTestBuilder.aLoginRequest().withEmail(null).withPassword(null).toJson())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(EMAIL_ERROR_PATH).value(EMAIL_REQUIRED_MESSAGE))
                .andExpect(jsonPath(PASSWORD_ERROR_PATH).value(PASSWORD_REQUIRED_MESSAGE));

        verify(authHandler, never()).login(any());
    }

    @Test
    void loginShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        performLogin(MALFORMED_JSON)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(MESSAGE_PATH).value(MALFORMED_REQUEST_MESSAGE));

        verify(authHandler, never()).login(any());
    }

    private ResultActions performLogin(String body) throws Exception {
        return mockMvc.perform(post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}