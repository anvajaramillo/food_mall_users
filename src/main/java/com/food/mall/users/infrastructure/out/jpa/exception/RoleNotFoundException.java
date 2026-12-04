package com.food.mall.users.infrastructure.out.jpa.exception;

public class RoleNotFoundException extends RuntimeException {

    public RoleNotFoundException (String message) {
        super(message);
    }
}
