package com.food.mall.users.application.handler;

import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;

public interface IUserHandler {

    UserResponseDto createOwner(UserRequestDto user);

    UserResponseDto createEmployee(UserRequestDto user);

    UserResponseDto createClient(UserRequestDto user);

    UserResponseDto findUserById(Long id);
}
