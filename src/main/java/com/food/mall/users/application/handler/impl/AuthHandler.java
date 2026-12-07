package com.food.mall.users.application.handler.impl;

import com.food.mall.users.application.dto.request.LoginRequestDto;
import com.food.mall.users.application.dto.response.LoginResponseDto;
import com.food.mall.users.application.handler.IAuthHandler;
import com.food.mall.users.domain.api.IAuthServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthHandler implements IAuthHandler {

    private final IAuthServicePort authService;

    @Override
    public LoginResponseDto login(LoginRequestDto request) {
        String token = authService.login(request.email(), request.password());
        return new LoginResponseDto(token);
    }
}