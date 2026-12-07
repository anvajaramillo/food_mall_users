package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.exception.InvalidCredentialsException;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.domain.spi.security.IPasswordEncoderPort;
import com.food.mall.users.domain.spi.security.ITokenProviderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseTest {

    private static final Long USER_ID = 1L;
    private static final String EMAIL = "ana.gomez@mail.com";
    private static final String NON_EXISTENT_EMAIL = "noexiste@mail.com";
    private static final String RAW_PASSWORD = UserModelTestBuilder.RAW_PASSWORD;
    private static final String ENCODED_PASSWORD = UserModelTestBuilder.ENCODED_PASSWORD;
    private static final String WRONG_PASSWORD = "OtraClave456";
    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.signature";
    private static final String INVALID_CREDENTIALS_MESSAGE = "Correo o clave incorrectos";

    private static final UserModel savedOwner = UserModelTestBuilder.aSavedOwner()
            .withId(USER_ID)
            .withEmail(EMAIL)
            .build();

    @Mock
    private IUserPersistencePort userPersistence;
    @Mock
    private IPasswordEncoderPort passwordEncoder;
    @Mock
    private ITokenProviderPort tokenProvider;
    @InjectMocks
    private AuthUseCase authUseCase;

    @Test
    void loginShouldReturnTokenWhenCredentialsAreValid() {
        when(userPersistence.findUserByEmail(EMAIL)).thenReturn(Optional.of(savedOwner));
        when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(tokenProvider.generateToken(savedOwner)).thenReturn(TOKEN);

        String result = authUseCase.login(EMAIL, RAW_PASSWORD);

        assertEquals(TOKEN, result);
    }

    @Test
    void loginShouldCallCollaboratorsInOrder() {
        when(userPersistence.findUserByEmail(EMAIL)).thenReturn(Optional.of(savedOwner));
        when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(tokenProvider.generateToken(savedOwner)).thenReturn(TOKEN);

        authUseCase.login(EMAIL, RAW_PASSWORD);

        InOrder order = inOrder(userPersistence, passwordEncoder, tokenProvider);
        order.verify(userPersistence).findUserByEmail(EMAIL);
        // raw password first, stored hash second
        order.verify(passwordEncoder).matches(RAW_PASSWORD, ENCODED_PASSWORD);
        order.verify(tokenProvider).generateToken(savedOwner);
    }

    @Test
    void loginShouldThrowInvalidCredentialsWhenEmailDoesNotExist() {
        when(userPersistence.findUserByEmail(NON_EXISTENT_EMAIL)).thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> authUseCase.login(NON_EXISTENT_EMAIL, RAW_PASSWORD));

        assertEquals(INVALID_CREDENTIALS_MESSAGE, exception.getMessage());
        // no user, so there is nothing to compare and no token to create
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    void loginShouldThrowInvalidCredentialsWhenPasswordIsWrong() {
        when(userPersistence.findUserByEmail(EMAIL)).thenReturn(Optional.of(savedOwner));
        when(passwordEncoder.matches(WRONG_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> authUseCase.login(EMAIL, WRONG_PASSWORD));

        assertEquals(INVALID_CREDENTIALS_MESSAGE, exception.getMessage());
        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    void loginShouldUseSameMessageForUnknownEmailAndWrongPassword() {
        when(userPersistence.findUserByEmail(NON_EXISTENT_EMAIL)).thenReturn(Optional.empty());
        when(userPersistence.findUserByEmail(EMAIL)).thenReturn(Optional.of(savedOwner));
        when(passwordEncoder.matches(WRONG_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

        InvalidCredentialsException unknownEmail = assertThrows(InvalidCredentialsException.class,
                () -> authUseCase.login(NON_EXISTENT_EMAIL, RAW_PASSWORD));
        InvalidCredentialsException wrongPassword = assertThrows(InvalidCredentialsException.class,
                () -> authUseCase.login(EMAIL, WRONG_PASSWORD));

        // a different message would reveal which emails are registered
        assertEquals(unknownEmail.getMessage(), wrongPassword.getMessage());
    }
}