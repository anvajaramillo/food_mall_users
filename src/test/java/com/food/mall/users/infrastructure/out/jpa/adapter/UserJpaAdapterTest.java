package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.entity.builder.UserEntityTestBuilder;
import com.food.mall.users.infrastructure.out.jpa.entity.UserEntity;
import com.food.mall.users.infrastructure.out.jpa.exception.UserNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserJpaAdapterTest {

    private static final Long GENERATED_ID = 1L;
    private static final Long NON_EXISTENT_ID = 999L;
    private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado";
    private static final String EXISTING_EMAIL = "ana.gomez@mail.com";
    private static final String NON_EXISTENT_EMAIL = "noexiste@mail.com";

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

    @Test
    void findUserByIdShouldReturnMappedModelWhenUserExists() {
        when(userRepository.findById(GENERATED_ID)).thenReturn(Optional.of(savedEntity));
        when(userMapper.toModel(savedEntity)).thenReturn(savedUser);

        UserModel result = userJpaAdapter.findUserById(GENERATED_ID);

        assertSame(savedUser, result);
        assertEquals(GENERATED_ID, result.getId());
    }

    @Test
    void findUserByIdShouldCallCollaboratorsInOrder() {
        when(userRepository.findById(GENERATED_ID)).thenReturn(Optional.of(savedEntity));
        when(userMapper.toModel(savedEntity)).thenReturn(savedUser);

        userJpaAdapter.findUserById(GENERATED_ID);

        InOrder order = inOrder(userRepository, userMapper);
        order.verify(userRepository).findById(GENERATED_ID);
        order.verify(userMapper).toModel(savedEntity);
    }

    @Test
    void findUserByIdShouldThrowUserNotFoundWhenUserDoesNotExist() {
        when(userRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> userJpaAdapter.findUserById(NON_EXISTENT_ID));

        assertEquals(USER_NOT_FOUND_MESSAGE, exception.getMessage());
        // the mapper must not run when there is no entity to map
        verify(userMapper, never()).toModel(any());
    }

    @Test
    void findUserByEmailShouldReturnMappedModelWhenUserExists() {
        when(userRepository.findByEmail(EXISTING_EMAIL)).thenReturn(Optional.of(savedEntity));
        when(userMapper.toModel(savedEntity)).thenReturn(savedUser);

        Optional<UserModel> result = userJpaAdapter.findUserByEmail(EXISTING_EMAIL);

        assertTrue(result.isPresent());
        assertSame(savedUser, result.get());
        verify(userRepository).findByEmail(EXISTING_EMAIL);
    }

    @Test
    void findUserByEmailShouldCallCollaboratorsInOrder() {
        when(userRepository.findByEmail(EXISTING_EMAIL)).thenReturn(Optional.of(savedEntity));
        when(userMapper.toModel(savedEntity)).thenReturn(savedUser);

        userJpaAdapter.findUserByEmail(EXISTING_EMAIL);

        InOrder order = inOrder(userRepository, userMapper);
        order.verify(userRepository).findByEmail(EXISTING_EMAIL);
        order.verify(userMapper).toModel(savedEntity);
    }

    @Test
    void findUserByEmailShouldReturnEmptyWhenUserDoesNotExist() {
        when(userRepository.findByEmail(NON_EXISTENT_EMAIL)).thenReturn(Optional.empty());

        Optional<UserModel> result = userJpaAdapter.findUserByEmail(NON_EXISTENT_EMAIL);

        // no exception here: the use case decides it is an invalid credential
        assertTrue(result.isEmpty());
        verify(userMapper, never()).toModel(any());
    }
}
