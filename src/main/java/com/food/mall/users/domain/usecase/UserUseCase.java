package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.api.IRoleServicePort;
import com.food.mall.users.domain.api.IUserServicePort;
import com.food.mall.users.domain.commonutil.DateUtil;
import com.food.mall.users.domain.exception.InvalidAgeException;
import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.domain.spi.security.IPasswordEncoderPort;

import java.time.LocalDate;

public class UserUseCase implements IUserServicePort {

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
        validateIsAdult(userModel.getBirthday());
        userModel.setRole(roleServicePort.getRoleById(Role.OWNER.getKey()));
        userModel.setPassword(passwordEncoder.encode(userModel.getPassword()));
        return userPersistence.createUser(userModel);
    }

    private void validateIsAdult(LocalDate birthday) {
        if (!dateUtil.isAdult(birthday)) {
            throw new InvalidAgeException(INVALID_AGE_EXCEPTION_MESSAGE);
        }
    }

    @Override
    public UserModel findUserById(Long id) {
        return userPersistence.findUserById(id);
    }

}
