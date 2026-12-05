package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.model.builder.RoleModelTestBuilder;
import com.food.mall.users.domain.spi.persistence.IRolePersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleUseCaseTest {

    private static final Long OWNER_ID = Role.OWNER.getKey();

    @Mock
    private IRolePersistencePort rolePersistence;
    @InjectMocks
    private RoleUseCase roleUseCase;

    @Test
    void getRoleByIdShouldReturnRoleFromPersistence() {
        RoleModel owner = RoleModelTestBuilder.anOwner().build();
        when(rolePersistence.getRoleById(OWNER_ID)).thenReturn(owner);

        RoleModel result = roleUseCase.getRoleById(OWNER_ID);

        assertSame(owner, result);
        verify(rolePersistence).getRoleById(OWNER_ID);
        verifyNoMoreInteractions(rolePersistence);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void getRoleByIdShouldQueryPersistenceWithEachRoleKey(Role role) {
        RoleModel expected = RoleModelTestBuilder.aRole().withId(role.getKey()).build();
        when(rolePersistence.getRoleById(role.getKey())).thenReturn(expected);

        RoleModel result = roleUseCase.getRoleById(role.getKey());

        assertEquals(role.getKey(), result.getId());
        verify(rolePersistence).getRoleById(role.getKey());
    }

    @Test
    void getRoleByIdShouldPropagateExceptionFromPersistence() {
        RuntimeException notFound = new RuntimeException("Role no encontrado");
        when(rolePersistence.getRoleById(OWNER_ID)).thenThrow(notFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> roleUseCase.getRoleById(OWNER_ID));

        assertSame(notFound, thrown);
    }
}
