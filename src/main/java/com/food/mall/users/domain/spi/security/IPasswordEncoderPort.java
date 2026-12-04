package com.food.mall.users.domain.spi.security;

public interface IPasswordEncoderPort {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
