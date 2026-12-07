package com.food.mall.users.application.handler;

import com.food.mall.users.application.dto.builder.LoginRequestDtoTestBuilder;
import com.food.mall.users.application.dto.builder.LoginResponseDtoTestBuilder;
import com.food.mall.users.application.dto.request.LoginRequestDto;
import com.food.mall.users.application.dto.response.LoginResponseDto;
import com.food.mall.users.application.handler.impl.AuthHandler;
import com.food.mall.users.domain.api.IAuthServicePort;
import com.food.mall.users.domain.exception.InvalidCredentialsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthHandlerTest {

    private static final String TOKEN = LoginResponseDtoTestBuilder.TOKEN;
    private static final String INVALID_CREDENTIALS_MESSAGE = "Correo o clave incorrectos";
    private static final String WRONG_PASSWORD = "OtraClave456";

    private static final LoginRequestDto request = LoginRequestDtoTestBuilder.aLoginRequest().build();
    private static final LoginRequestDto wrongPasswordRequest =
            LoginRequestDtoTestBuilder.aLoginRequest().withPassword(WRONG_PASSWORD).build();

    @Mock
    private IAuthServicePort authService;
    @InjectMocks
    private AuthHandler authHandler;

    @Test
    void loginShouldReturnTokenFromService() {
        when(authService.login(request.email(), request.password())).thenReturn(TOKEN);

        LoginResponseDto result = authHandler.login(request);

        assertEquals(TOKEN, result.token());
    }

    @Test
    void loginShouldPassEmailAndPasswordToService() {
        when(authService.login(request.email(), request.password())).thenReturn(TOKEN);

        authHandler.login(request);

        // the handler only unpacks the DTO; it must call the service exactly once with the same values
        verify(authService).login(request.email(), request.password());
        verifyNoMoreInteractions(authService);
    }

    @Test
    void loginShouldPropagateInvalidCredentials() {
        InvalidCredentialsException expected = new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE);
        when(authService.login(wrongPasswordRequest.email(), wrongPasswordRequest.password())).thenThrow(expected);

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> authHandler.login(wrongPasswordRequest));

        // the handler must not wrap or translate domain exceptions
        assertSame(expected, exception);
    }
}