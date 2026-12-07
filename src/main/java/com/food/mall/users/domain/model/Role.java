package com.food.mall.users.domain.model;

import lombok.Getter;

import java.util.Arrays;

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

    public static Role fromKey(Long key) {
        return Arrays.stream(values())
                .filter(role -> role.key.equals(key))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown role key: " + key));
    }
}
