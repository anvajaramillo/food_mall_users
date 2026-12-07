package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.api.IAuthServicePort;
import com.food.mall.users.domain.exception.InvalidCredentialsException;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.domain.spi.security.IPasswordEncoderPort;
import com.food.mall.users.domain.spi.security.ITokenProviderPort;

public class AuthUseCase implements IAuthServicePort {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Correo o clave incorrectos";

    private final IUserPersistencePort userPersistence;
    private final IPasswordEncoderPort passwordEncoder;
    private final ITokenProviderPort tokenProvider;

    public AuthUseCase(IUserPersistencePort userPersistence,
                       IPasswordEncoderPort passwordEncoder,
                       ITokenProviderPort tokenProvider) {
        this.userPersistence = userPersistence;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public String login(String email, String password) {
        // same error for unknown email and wrong password, so valid emails cannot be guessed
        UserModel user = userPersistence.findUserByEmail(email)
                .filter(found -> passwordEncoder.matches(password, found.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE));
        return tokenProvider.generateToken(user);
    }
}