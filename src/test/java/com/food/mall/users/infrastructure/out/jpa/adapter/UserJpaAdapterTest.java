package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.builder.UserEntityTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.entity.UserEntity;
import com.food.mall.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserJpaAdapterTest {

    private static final Long GENERATED_ID = 1L;

    @Mock
    private IUserRepository userRepository;
    @Mock
    private IUserEntityMapper userMapper;
    @InjectMocks
    private UserJpaAdapter userJpaAdapter;

    private static final UserModel userToSave = UserModelTestBuilder.anOwner()
            .withPassword(UserModelTestBuilder.ENCODED_PASSWORD)
            .build();
    private static final UserModel savedUser = UserModelTestBuilder.aSavedOwner().withId(GENERATED_ID).build();
    private static final UserEntity entityToSave = UserEntityTestBuilder.anOwner().withId(null).build();
    private static final UserEntity savedEntity = UserEntityTestBuilder.anOwner().withId(GENERATED_ID).build();

    @Test
    void createUserShouldSaveAndReturnMappedModel() {
        when(userMapper.toEntity(userToSave)).thenReturn(entityToSave);
        when(userRepository.save(entityToSave)).thenReturn(savedEntity);
        when(userMapper.toModel(savedEntity)).thenReturn(savedUser);

        UserModel result = userJpaAdapter.createUser(userToSave);

        assertSame(savedUser, result);
        assertEquals(GENERATED_ID, result.getId());
        assertEquals(userToSave.getEmail(), result.getEmail());
        assertEquals(UserModelTestBuilder.ENCODED_PASSWORD, result.getPassword());
    }

    @Test
    void createUserShouldCallCollaboratorsInOrder() {
        when(userMapper.toEntity(userToSave)).thenReturn(entityToSave);
        when(userRepository.save(entityToSave)).thenReturn(savedEntity);
        when(userMapper.toModel(savedEntity)).thenReturn(savedUser);

        userJpaAdapter.createUser(userToSave);

        InOrder order = inOrder(userMapper, userRepository);
        order.verify(userMapper).toEntity(userToSave);
        order.verify(userRepository).save(entityToSave);
        order.verify(userMapper).toModel(savedEntity);
    }

    @Test
    void createUserShouldPropagateDataIntegrityViolation() {
        when(userMapper.toEntity(userToSave)).thenReturn(entityToSave);
        when(userRepository.save(entityToSave))
                .thenThrow(new DataIntegrityViolationException("duplicate key value violates unique constraint"));

        assertThrows(DataIntegrityViolationException.class,
                () -> userJpaAdapter.createUser(userToSave));

        verify(userMapper, never()).toModel(any());
    }
}
