package com.food.mall.users.application.dto.builder;

import com.food.mall.users.application.dto.request.LoginRequestDto;

public class LoginRequestDtoTestBuilder {

    private String email = "ana.gomez@mail.com";
    private String password = "MiClave123";

    private LoginRequestDtoTestBuilder() {
    }

    public static LoginRequestDtoTestBuilder aLoginRequest() {
        return new LoginRequestDtoTestBuilder();
    }

    public static LoginRequestDtoTestBuilder anInvalidLoginRequest() {
        return aLoginRequest()
                .withEmail("correo-malo")
                .withPassword("");
    }

    public LoginRequestDtoTestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public LoginRequestDtoTestBuilder withPassword(String password) {
        this.password = password;
        return this;
    }

    public LoginRequestDto build() {
        return new LoginRequestDto(email, password);
    }

    public String toJson() {
        return """
                {
                  "email": %s,
                  "password": %s
                }
                """.formatted(quote(email), quote(password));
    }

    private static String quote(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}