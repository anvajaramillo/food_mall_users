package com.food.mall.users.application.handler;

import com.food.mall.users.application.dto.builder.UserRequestDtoTestBuilder;
import com.food.mall.users.application.dto.builder.UserResponseDtoTestBuilder;
import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.application.handler.impl.UserHandler;
import com.food.mall.users.application.mapper.IUserDtoMapper;
import com.food.mall.users.domain.api.IUserServicePort;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserHandlerTest {

    private static final Long GENERATED_ID = 1L;

    @Mock
    private IUserServicePort userService;
    @Mock
    private IUserDtoMapper userDtoMapper;
    @InjectMocks
    private UserHandler userHandler;

    private static final UserRequestDto request = UserRequestDtoTestBuilder.anOwnerRequest().build();
    private static final UserModel modelToCreate = UserModelTestBuilder.aUser().build();
    private static final UserModel createdModel = UserModelTestBuilder.aSavedOwner().withId(GENERATED_ID).build();
    private static final UserResponseDto response = UserResponseDtoTestBuilder.anOwnerResponse().withId(GENERATED_ID).build();
    private static final UserModel createdEmployee = UserModelTestBuilder.anEmployee()
            .withId(GENERATED_ID)
            .withPassword(UserModelTestBuilder.ENCODED_PASSWORD)
            .build();
    private static final UserResponseDto employeeResponse =
            UserResponseDtoTestBuilder.anEmployeeResponse().withId(GENERATED_ID).build();
    private static final UserModel createdClient = UserModelTestBuilder.aClient()
            .withId(GENERATED_ID)
            .withPassword(UserModelTestBuilder.ENCODED_PASSWORD)
            .build();
    private static final UserResponseDto clientResponse =
            UserResponseDtoTestBuilder.aClientResponse().withId(GENERATED_ID).build();

    private void givenSuccessfulCreation() {
        when(userDtoMapper.toModel(request)).thenReturn(modelToCreate);
        when(userService.createOwner(modelToCreate)).thenReturn(createdModel);
        when(userDtoMapper.toResponse(createdModel)).thenReturn(response);
    }

    private void givenExistingUser() {
        when(userService.findUserById(GENERATED_ID)).thenReturn(createdModel);
        when(userDtoMapper.toResponse(createdModel)).thenReturn(response);
    }

    private void givenSuccessfulEmployeeCreation() {
        when(userDtoMapper.toModel(request)).thenReturn(modelToCreate);
        when(userService.createEmployee(modelToCreate)).thenReturn(createdEmployee);
        when(userDtoMapper.toResponse(createdEmployee)).thenReturn(employeeResponse);
    }

    private void givenSuccessfulClientCreation() {
        when(userDtoMapper.toModel(request)).thenReturn(modelToCreate);
        when(userService.createClient(modelToCreate)).thenReturn(createdClient);
        when(userDtoMapper.toResponse(createdClient)).thenReturn(clientResponse);
    }

    @Test
    void createOwnerShouldReturnMappedResponse() {
        givenSuccessfulCreation();

        UserResponseDto result = userHandler.createOwner(request);

        assertSame(response, result);
    }

    @Test
    void createOwnerShouldCallCollaboratorsInOrder() {
        givenSuccessfulCreation();

        userHandler.createOwner(request);

        InOrder order = inOrder(userDtoMapper, userService);
        order.verify(userDtoMapper).toModel(request);
        order.verify(userService).createOwner(modelToCreate);
        order.verify(userDtoMapper).toResponse(createdModel);
        order.verifyNoMoreInteractions();
    }

    @Test
    void createOwnerShouldPropagateExceptionFromUseCase() {
        InvalidAgeException invalidAge = new InvalidAgeException("el propietario debe ser mayor de edad");
        when(userDtoMapper.toModel(request)).thenReturn(modelToCreate);
        when(userService.createOwner(modelToCreate)).thenThrow(invalidAge);

        InvalidAgeException thrown = assertThrows(InvalidAgeException.class,
                () -> userHandler.createOwner(request));

        assertSame(invalidAge, thrown);
        verify(userDtoMapper, never()).toResponse(any());
    }

    @Test
    void findUserByIdShouldReturnMappedResponse() {
        givenExistingUser();

        UserResponseDto result = userHandler.findUserById(GENERATED_ID);

        assertSame(response, result);
    }

    @Test
    void findUserByIdShouldCallCollaboratorsInOrder() {
        givenExistingUser();

        userHandler.findUserById(GENERATED_ID);

        InOrder order = inOrder(userService, userDtoMapper);
        order.verify(userService).findUserById(GENERATED_ID);
        order.verify(userDtoMapper).toResponse(createdModel);
        order.verifyNoMoreInteractions();
    }

    @Test
    void findUserByIdShouldPropagateExceptionFromUseCase() {
        RuntimeException notFound = new RuntimeException("Usuario no encontrado");
        when(userService.findUserById(GENERATED_ID)).thenThrow(notFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userHandler.findUserById(GENERATED_ID));

        assertSame(notFound, thrown);
        // nothing to map when the use case fails
        verify(userDtoMapper, never()).toResponse(any());
    }

    @Test
    void createEmployeeShouldReturnMappedResponse() {
        givenSuccessfulEmployeeCreation();

        UserResponseDto result = userHandler.createEmployee(request);

        assertSame(employeeResponse, result);
    }

    @Test
    void createEmployeeShouldCallCollaboratorsInOrder() {
        givenSuccessfulEmployeeCreation();

        userHandler.createEmployee(request);

        InOrder order = inOrder(userDtoMapper, userService);
        order.verify(userDtoMapper).toModel(request);
        order.verify(userService).createEmployee(modelToCreate);
        order.verify(userDtoMapper).toResponse(createdEmployee);
        order.verifyNoMoreInteractions();
    }

    @Test
    void createEmployeeShouldPropagateExceptionFromUseCase() {
        RuntimeException roleNotFound = new RuntimeException("Role no encontrado");
        when(userDtoMapper.toModel(request)).thenReturn(modelToCreate);
        when(userService.createEmployee(modelToCreate)).thenThrow(roleNotFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userHandler.createEmployee(request));

        assertSame(roleNotFound, thrown);
        verify(userDtoMapper, never()).toResponse(any());
    }

    @Test
    void createClientShouldReturnMappedResponse() {
        givenSuccessfulClientCreation();

        UserResponseDto result = userHandler.createClient(request);

        assertSame(clientResponse, result);
    }

    @Test
    void createClientShouldCallCollaboratorsInOrder() {
        givenSuccessfulClientCreation();

        userHandler.createClient(request);

        InOrder order = inOrder(userDtoMapper, userService);
        order.verify(userDtoMapper).toModel(request);
        order.verify(userService).createClient(modelToCreate);
        order.verify(userDtoMapper).toResponse(createdClient);
        order.verifyNoMoreInteractions();
    }

    @Test
    void createClientShouldPropagateExceptionFromUseCase() {
        RuntimeException roleNotFound = new RuntimeException("Role no encontrado");
        when(userDtoMapper.toModel(request)).thenReturn(modelToCreate);
        when(userService.createClient(modelToCreate)).thenThrow(roleNotFound);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> userHandler.createClient(request));

        assertSame(roleNotFound, thrown);
        verify(userDtoMapper, never()).toResponse(any());
    }
}
