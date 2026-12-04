package com.food.mall.users.domain.model;

import lombok.Getter;

public enum Role {
    ADMINISTRATOR(1),
    OWNER(2),
    EMPLOYEE(3),
    CLIENT(4);

    @Getter
    private final Long key;

    Role(long key) {
        this.key = key;
    }
}
