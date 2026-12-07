package com.food.mall.users.domain.api;

public interface IAuthServicePort {

    String login(String email, String password);
}