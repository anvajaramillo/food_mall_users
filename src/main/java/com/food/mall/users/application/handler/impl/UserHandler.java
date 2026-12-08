package com.food.mall.users.application.handler.impl;

import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.application.handler.IUserHandler;
import com.food.mall.users.application.mapper.IUserDtoMapper;
import com.food.mall.users.domain.api.IUserServicePort;
import com.food.mall.users.domain.model.UserModel;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class UserHandler implements IUserHandler {

    private final IUserServicePort userService;
    private final IUserDtoMapper userDtoMapper;

    @Override
    public UserResponseDto createOwner(UserRequestDto user) {
        UserModel userModel = userService.createOwner(userDtoMapper.toModel(user));
        return userDtoMapper.toResponse(userModel);
    }

    @Override
    public UserResponseDto createEmployee(UserRequestDto user) {
        UserModel userModel = userService.createEmployee(userDtoMapper.toModel(user));
        return userDtoMapper.toResponse(userModel);
    }

    @Override
    public UserResponseDto createClient(UserRequestDto user) {
        UserModel userModel = userService.createClient(userDtoMapper.toModel(user));
        return userDtoMapper.toResponse(userModel);
    }

    @Override
    public UserResponseDto findUserById(Long id) {
        UserModel userModel = userService.findUserById(id);
        return userDtoMapper.toResponse(userModel);
    }
}
