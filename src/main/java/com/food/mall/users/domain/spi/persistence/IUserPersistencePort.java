package com.food.mall.users.domain.spi.persistence;

import com.food.mall.users.domain.model.UserModel;

public interface IUserPersistencePort {

    UserModel createUser(UserModel user);

    UserModel findUserById(Long id);
}
