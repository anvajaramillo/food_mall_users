package com.food.mall.users.domain.spi.security;

import com.food.mall.users.domain.model.UserModel;

public interface ITokenProviderPort {

    String generateToken(UserModel user);
}
