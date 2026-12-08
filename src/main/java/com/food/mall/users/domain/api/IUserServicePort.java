package com.food.mall.users.domain.api;

import com.food.mall.users.domain.model.UserModel;

public interface IUserServicePort {

    UserModel createOwner(UserModel userModel);

    UserModel createEmployee(UserModel userModel);

    UserModel createClient(UserModel userModel);

    UserModel findUserById(Long id);
}
