package com.food.mall.users.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoleTest {

    private static final String UNKNOWN_ROLE_MESSAGE = "Unknown role key: ";

    @ParameterizedTest
    @EnumSource(Role.class)
    void fromKeyShouldReturnRoleForItsOwnKey(Role role) {
        assertSame(role, Role.fromKey(role.getKey()));
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 1L, 6L, 99L})
    void fromKeyShouldThrowWhenKeyIsUnknown(Long unknownKey) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Role.fromKey(unknownKey));

        assertEquals(UNKNOWN_ROLE_MESSAGE + unknownKey, exception.getMessage());
    }

    @ParameterizedTest
    @NullSource
    void fromKeyShouldThrowWhenKeyIsNull(Long nullKey) {
        assertThrows(IllegalArgumentException.class, () -> Role.fromKey(nullKey));
    }
}