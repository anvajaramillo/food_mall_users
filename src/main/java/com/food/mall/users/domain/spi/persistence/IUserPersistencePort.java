package com.food.mall.users.domain.spi.persistence;

import com.food.mall.users.domain.model.UserModel;

import java.util.Optional;

public interface IUserPersistencePort {

    UserModel createUser(UserModel user);

    UserModel findUserById(Long id);

    Optional<UserModel> findUserByEmail(String email);
}
