package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.model.builder.RoleModelTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.entity.builder.RoleEntityTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.entity.RoleEntity;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.mapper.IRoleEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleJpaAdapterTest {

    private static final Long OWNER_ID = Role.OWNER.getKey();
    private static final Long NON_EXISTENT_ID = 99L;

    @Mock
    private IRoleRepository roleRepository;
    @Mock
    private IRoleEntityMapper roleMapper;
    @InjectMocks
    private RoleJpaAdapter roleJpaAdapter;

    @Test
    void getRoleByIdShouldReturnMappedRoleWhenExists() {
        RoleEntity roleEntity = RoleEntityTestBuilder.anOwner().build();
        RoleModel roleModel = RoleModelTestBuilder.anOwner().build();
        when(roleRepository.findById(OWNER_ID)).thenReturn(Optional.of(roleEntity));
        when(roleMapper.toModel(roleEntity)).thenReturn(roleModel);

        RoleModel result = roleJpaAdapter.getRoleById(OWNER_ID);

        assertSame(roleModel, result);
        assertEquals(OWNER_ID, result.getId());
        verify(roleRepository).findById(OWNER_ID);
        verify(roleMapper).toModel(roleEntity);
    }

    @Test
    void getRoleByIdShouldCallCollaboratorsInOrder() {
        RoleEntity roleEntity = RoleEntityTestBuilder.anOwner().build();
        RoleModel roleModel = RoleModelTestBuilder.anOwner().build();
        when(roleRepository.findById(OWNER_ID)).thenReturn(Optional.of(roleEntity));
        when(roleMapper.toModel(roleEntity)).thenReturn(roleModel);

        roleJpaAdapter.getRoleById(OWNER_ID);

        InOrder order = inOrder(roleRepository, roleMapper);
        order.verify(roleRepository).findById(OWNER_ID);
        order.verify(roleMapper).toModel(roleEntity);
        order.verifyNoMoreInteractions();
    }

    @Test
    void getRoleByIdShouldThrowWhenRoleDoesNotExist() {
        when(roleRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        RoleNotFoundException exception = assertThrows(RoleNotFoundException.class,
                () -> roleJpaAdapter.getRoleById(NON_EXISTENT_ID));

        assertEquals("Role no encontrado", exception.getMessage());
        verify(roleMapper, never()).toModel(any());
    }
}
