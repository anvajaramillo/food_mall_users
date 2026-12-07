package com.food.mall.users.application.dto.builder;

import com.food.mall.users.application.dto.response.LoginResponseDto;

public class LoginResponseDtoTestBuilder {

    public static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.signature";

    private String token = TOKEN;

    private LoginResponseDtoTestBuilder() {
    }

    public static LoginResponseDtoTestBuilder aLoginResponse() {
        return new LoginResponseDtoTestBuilder();
    }

    public LoginResponseDtoTestBuilder withToken(String token) {
        this.token = token;
        return this;
    }

    public LoginResponseDto build() {
        return new LoginResponseDto(token);
    }
}