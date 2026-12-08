package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.api.IRoleServicePort;
import com.food.mall.users.domain.commonutil.DateUtil;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.exception.RequiredFieldException;
import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.RoleModelTestBuilder;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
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
import static org.junit.jupiter.api.Assertions.assertNull;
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
    private static final Long EMPLOYEE_ROLE_ID = Role.EMPLOYEE.getKey();
    private static final String BIRTHDAY_REQUIRED_MESSAGE = "la fecha de nacimiento es obligatoria para el propietario";
    private static final Long CLIENT_ROLE_ID = Role.CLIENT.getKey();

    @Mock
    private IUserPersistencePort userPersistence;
    @Mock
    private IRoleServicePort roleServicePort;
    @Mock
    private IPasswordEncoderPort passwordEncoder;
    @Mock
    private DateUtil dateUtil;
    @InjectMocks
    private UserUseCase userUseCase;

    private final UserModel request = UserModelTestBuilder.aUser().build();
    private final RoleModel ownerRole = RoleModelTestBuilder.anOwner().build();
    private final RoleModel employeeRole = RoleModelTestBuilder.anEmployee().build();
    private final RoleModel clientRole = RoleModelTestBuilder.aClient().build();

    private void givenValidOwnerFlow() {
        when(dateUtil.isAdult(request.getBirthday())).thenReturn(true);
        when(roleServicePort.getRoleById(OWNER_ROLE_ID)).thenReturn(ownerRole);
        when(passwordEncoder.encode(UserModelTestBuilder.RAW_PASSWORD))
                .thenReturn(UserModelTestBuilder.ENCODED_PASSWORD);
    }

    private void givenValidEmployeeFlow() {
        when(roleServicePort.getRoleById(EMPLOYEE_ROLE_ID)).thenReturn(employeeRole);
        when(passwordEncoder.encode(UserModelTestBuilder.RAW_PASSWORD))
                .thenReturn(UserModelTestBuilder.ENCODED_PASSWORD);
    }

    private void givenValidClientFlow() {
        when(roleServicePort.getRoleById(CLIENT_ROLE_ID)).thenReturn(clientRole);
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

        InOrder order = inOrder(dateUtil, roleServicePort, passwordEncoder, userPersistence);
        order.verify(dateUtil).isAdult(request.getBirthday());
        order.verify(roleServicePort).getRoleById(OWNER_ROLE_ID);
        order.verify(passwordEncoder).encode(UserModelTestBuilder.RAW_PASSWORD);
        order.verify(userPersistence).createUser(any(UserModel.class));
    }

    @Test
    void createOwnerShouldThrowWhenUserIsNotAdult() {
        when(dateUtil.isAdult(request.getBirthday())).thenReturn(false);

        InvalidAgeException exception = assertThrows(InvalidAgeException.class,
                () -> userUseCase.createOwner(request));

        assertEquals(INVALID_AGE_MESSAGE, exception.getMessage());
        verifyNoInteractions(roleServicePort, passwordEncoder, userPersistence);
    }

    @Test
    void createOwnerShouldPropagateErrorWhenRoleIsMissing() {
        when(dateUtil.isAdult(request.getBirthday())).thenReturn(true);
        RuntimeException roleNotFound = new RuntimeException("Role no encontrado");
        when(roleServicePort.getRoleById(OWNER_ROLE_ID)).thenThrow(roleNotFound);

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

    @Test
    void createOwnerShouldThrowWhenBirthdayIsMissing() {
        UserModel ownerWithoutBirthday = UserModelTestBuilder.aUser().withBirthday(null).build();

        RequiredFieldException exception = assertThrows(RequiredFieldException.class,
                () -> userUseCase.createOwner(ownerWithoutBirthday));

        assertEquals(BIRTHDAY_REQUIRED_MESSAGE, exception.getMessage());
        // the missing birthday must be detected before the age check and before saving
        verifyNoInteractions(dateUtil, roleServicePort, passwordEncoder, userPersistence);
    }

    @Test
    void createEmployeeShouldAssignEmployeeRoleEncodePasswordAndSave() {
        givenValidEmployeeFlow();
        UserModel saved = UserModelTestBuilder.anEmployee()
                .withId(GENERATED_ID)
                .withPassword(UserModelTestBuilder.ENCODED_PASSWORD)
                .build();
        when(userPersistence.createUser(any(UserModel.class))).thenReturn(saved);

        UserModel result = userUseCase.createEmployee(request);

        assertSame(saved, result);

        ArgumentCaptor<UserModel> captor = ArgumentCaptor.forClass(UserModel.class);
        verify(userPersistence).createUser(captor.capture());
        UserModel sentToPersistence = captor.getValue();
        assertSame(employeeRole, sentToPersistence.getRole());
        assertEquals(UserModelTestBuilder.ENCODED_PASSWORD, sentToPersistence.getPassword());
        assertEquals(request.getEmail(), sentToPersistence.getEmail());
    }

    @Test
    void createEmployeeShouldSaveWhenBirthdayIsMissing() {
        givenValidEmployeeFlow();
        UserModel employeeWithoutBirthday = UserModelTestBuilder.aUser().withBirthday(null).build();
        when(userPersistence.createUser(any(UserModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserModel result = userUseCase.createEmployee(employeeWithoutBirthday);

        assertNull(result.getBirthday());
        assertSame(employeeRole, result.getRole());
        // employees have no age rule
        verifyNoInteractions(dateUtil);
    }

    @Test
    void createEmployeeShouldExecuteStepsInOrder() {
        givenValidEmployeeFlow();

        userUseCase.createEmployee(request);

        InOrder order = inOrder(roleServicePort, passwordEncoder, userPersistence);
        order.verify(roleServicePort).getRoleById(EMPLOYEE_ROLE_ID);
        order.verify(passwordEncoder).encode(UserModelTestBuilder.RAW_PASSWORD);
        order.verify(userPersistence).createUser(any(UserModel.class));
    }

    @Test
    void createEmployeeShouldPropagateErrorWhenRoleIsMissing() {
        RuntimeException roleNotFound = new RuntimeException("Role no encontrado");
        when(roleServicePort.getRoleById(EMPLOYEE_ROLE_ID)).thenThrow(roleNotFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userUseCase.createEmployee(request));

        assertSame(roleNotFound, thrown);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userPersistence, never()).createUser(any());
    }

    @Test
    void createClientShouldAssignClientRoleEncodePasswordAndSave() {
        givenValidClientFlow();
        UserModel saved = UserModelTestBuilder.aClient()
                .withId(GENERATED_ID)
                .withPassword(UserModelTestBuilder.ENCODED_PASSWORD)
                .build();
        when(userPersistence.createUser(any(UserModel.class))).thenReturn(saved);

        UserModel result = userUseCase.createClient(request);

        assertSame(saved, result);

        ArgumentCaptor<UserModel> captor = ArgumentCaptor.forClass(UserModel.class);
        verify(userPersistence).createUser(captor.capture());
        UserModel sentToPersistence = captor.getValue();
        assertSame(clientRole, sentToPersistence.getRole());
        assertEquals(UserModelTestBuilder.ENCODED_PASSWORD, sentToPersistence.getPassword());
        assertEquals(request.getEmail(), sentToPersistence.getEmail());
    }

    @Test
    void createClientShouldSaveWhenBirthdayIsMissing() {
        givenValidClientFlow();
        UserModel clientWithoutBirthday = UserModelTestBuilder.aUser().withBirthday(null).build();
        when(userPersistence.createUser(any(UserModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserModel result = userUseCase.createClient(clientWithoutBirthday);

        assertNull(result.getBirthday());
        assertSame(clientRole, result.getRole());
        // clients have no age rule
        verifyNoInteractions(dateUtil);
    }

    @Test
    void createClientShouldExecuteStepsInOrder() {
        givenValidClientFlow();

        userUseCase.createClient(request);

        InOrder order = inOrder(roleServicePort, passwordEncoder, userPersistence);
        order.verify(roleServicePort).getRoleById(CLIENT_ROLE_ID);
        order.verify(passwordEncoder).encode(UserModelTestBuilder.RAW_PASSWORD);
        order.verify(userPersistence).createUser(any(UserModel.class));
    }

    @Test
    void createClientShouldPropagateErrorWhenRoleIsMissing() {
        RuntimeException roleNotFound = new RuntimeException("Role no encontrado");
        when(roleServicePort.getRoleById(CLIENT_ROLE_ID)).thenThrow(roleNotFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userUseCase.createClient(request));

        assertSame(roleNotFound, thrown);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userPersistence, never()).createUser(any());
    }
}
