package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.api.IRoleServicePort;
import com.food.mall.users.domain.api.IUserServicePort;
import com.food.mall.users.domain.commonutil.DateUtil;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.exception.RequiredFieldException;
import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.domain.spi.security.IPasswordEncoderPort;

import java.time.LocalDate;

public class UserUseCase implements IUserServicePort {

    private static final String BIRTHDAY_REQUIRED_EXCEPTION_MESSAGE = "la fecha de nacimiento es obligatoria para el propietario";
    private static final String INVALID_AGE_EXCEPTION_MESSAGE = "el propietario debe ser mayor de edad";

    private final DateUtil dateUtil;
    private final IUserPersistencePort userPersistence;
    private final IRoleServicePort roleServicePort;
    private final IPasswordEncoderPort passwordEncoder;

    public UserUseCase(DateUtil dateUtil, IUserPersistencePort userPersistence, IRoleServicePort roleServicePort, IPasswordEncoderPort passwordEncoder) {
        this.dateUtil = dateUtil;
        this.userPersistence = userPersistence;
        this.roleServicePort = roleServicePort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserModel createOwner(UserModel userModel) {
        validateBirthdayIsPresent(userModel.getBirthday());
        validateIsAdult(userModel.getBirthday());
        return createUserWithRole(userModel, Role.OWNER);
    }

    @Override
    public UserModel createEmployee(UserModel userModel) {
        // employees have no age rule in HU6
        return createUserWithRole(userModel, Role.EMPLOYEE);
    }

    @Override
    public UserModel createClient(UserModel userModel) {
        return createUserWithRole(userModel, Role.CLIENT);
    }

    @Override
    public UserModel findUserById(Long id) {
        return userPersistence.findUserById(id);
    }

    // the role is always set by the domain, never taken from the request
    private UserModel createUserWithRole(UserModel userModel, Role role) {
        userModel.setRole(roleServicePort.getRoleById(role.getKey()));
        userModel.setPassword(passwordEncoder.encode(userModel.getPassword()));
        return userPersistence.createUser(userModel);
    }

    private void validateBirthdayIsPresent(LocalDate birthday) {
        if (birthday == null) {
            throw new RequiredFieldException(BIRTHDAY_REQUIRED_EXCEPTION_MESSAGE);
        }
    }


    private void validateIsAdult(LocalDate birthday) {
        if (!dateUtil.isAdult(birthday)) {
            throw new InvalidAgeException(INVALID_AGE_EXCEPTION_MESSAGE);
        }
    }

}
