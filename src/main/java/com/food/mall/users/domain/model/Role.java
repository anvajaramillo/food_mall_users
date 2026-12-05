package com.food.mall.users.domain.model;

import lombok.Getter;

public enum Role {
    ADMINISTRATOR(2),
    OWNER(3),
    EMPLOYEE(4),
    CLIENT(5);

    @Getter
    private final Long key;

    Role(long key) {
        this.key = key;
    }
}
