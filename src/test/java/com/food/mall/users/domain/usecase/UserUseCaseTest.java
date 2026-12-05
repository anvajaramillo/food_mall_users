package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.commonutil.DateUtil;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.RoleModelTestBuilder;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import com.food.mall.users.domain.spi.persistence.IRolePersistencePort;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.domain.spi.security.IPasswordEncoderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserUseCaseTest {

    private static final Long OWNER_ROLE_ID = Role.OWNER.getKey();
    private static final Long GENERATED_ID = 1L;
    private static final String INVALID_AGE_MESSAGE = "el propietario debe ser mayor de edad";

    @Mock
    private IUserPersistencePort userPersistence;
    @Mock
    private IRolePersistencePort rolePersistencePort;
    @Mock
    private IPasswordEncoderPort passwordEncoder;
    @Mock
    private DateUtil dateUtil;
    @InjectMocks
    private UserUseCase userUseCase;

    private UserModel request = UserModelTestBuilder.aUser().build();
    private RoleModel ownerRole = RoleModelTestBuilder.anOwner().build();

    private void givenValidOwnerFlow() {
        when(dateUtil.isAdult(request.getBirthday())).thenReturn(true);
        when(rolePersistencePort.getRoleById(OWNER_ROLE_ID)).thenReturn(ownerRole);
        when(passwordEncoder.encode(UserModelTestBuilder.RAW_PASSWORD))
                .thenReturn(UserModelTestBuilder.ENCODED_PASSWORD);
    }

    @Test
    void createOwnerShouldValidateBirthdayAssignOwnerRoleEncodePasswordAndSave() {
        givenValidOwnerFlow();
        UserModel saved = UserModelTestBuilder.aSavedOwner().withId(GENERATED_ID).build();
        when(userPersistence.createUser(any(UserModel.class))).thenReturn(saved);

        UserModel result = userUseCase.createOwner(request);

        assertSame(saved, result);

        ArgumentCaptor<UserModel> captor = ArgumentCaptor.forClass(UserModel.class);
        verify(userPersistence).createUser(captor.capture());
        UserModel sentToPersistence = captor.getValue();
        assertSame(ownerRole, sentToPersistence.getRole());
        assertEquals(UserModelTestBuilder.ENCODED_PASSWORD, sentToPersistence.getPassword());
        assertEquals(request.getEmail(), sentToPersistence.getEmail());
        verify(dateUtil).isAdult(request.getBirthday());
    }

    @Test
    void createOwnerShouldExecuteStepsInOrder() {
        givenValidOwnerFlow();

        userUseCase.createOwner(request);

        InOrder order = inOrder(dateUtil, rolePersistencePort, passwordEncoder, userPersistence);
        order.verify(dateUtil).isAdult(request.getBirthday());
        order.verify(rolePersistencePort).getRoleById(OWNER_ROLE_ID);
        order.verify(passwordEncoder).encode(UserModelTestBuilder.RAW_PASSWORD);
        order.verify(userPersistence).createUser(any(UserModel.class));
    }

    @Test
    void createOwnerShouldThrowWhenUserIsNotAdult() {
        when(dateUtil.isAdult(request.getBirthday())).thenReturn(false);

        InvalidAgeException exception = assertThrows(InvalidAgeException.class,
                () -> userUseCase.createOwner(request));

        assertEquals(INVALID_AGE_MESSAGE, exception.getMessage());
        verifyNoInteractions(rolePersistencePort, passwordEncoder, userPersistence);
    }

    @Test
    void createOwnerShouldPropagateErrorWhenRoleIsMissing() {
        when(dateUtil.isAdult(request.getBirthday())).thenReturn(true);
        RuntimeException roleNotFound = new RuntimeException("Role no encontrado");
        when(rolePersistencePort.getRoleById(OWNER_ROLE_ID)).thenThrow(roleNotFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userUseCase.createOwner(request));

        assertSame(roleNotFound, thrown);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userPersistence, never()).createUser(any());
    }

    @Test
    void findUserByIdShouldReturnUserFromPersistence() {
        UserModel saved = UserModelTestBuilder.aSavedOwner()
                .withId(GENERATED_ID)
                .withRole(ownerRole)
                .build();
        when(userPersistence.findUserById(GENERATED_ID)).thenReturn(saved);

        UserModel result = userUseCase.findUserById(GENERATED_ID);

        assertSame(saved, result);
        verify(userPersistence).findUserById(GENERATED_ID);
    }

    @Test
    void findUserByIdShouldPropagateErrorWhenUserIsNotFound() {
        RuntimeException notFound = new RuntimeException("Usuario no encontrado");
        when(userPersistence.findUserById(GENERATED_ID)).thenThrow(notFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userUseCase.findUserById(GENERATED_ID));

        assertSame(notFound, thrown);
    }
}
