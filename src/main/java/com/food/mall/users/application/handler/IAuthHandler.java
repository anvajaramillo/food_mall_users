package com.food.mall.users.application.handler;

import com.food.mall.users.application.dto.request.LoginRequestDto;
import com.food.mall.users.application.dto.response.LoginResponseDto;

public interface IAuthHandler {

    LoginResponseDto login(LoginRequestDto request);
}