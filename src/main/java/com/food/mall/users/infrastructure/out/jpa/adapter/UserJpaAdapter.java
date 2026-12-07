package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.infrastructure.out.jpa.entity.UserEntity;
import com.food.mall.users.infrastructure.out.jpa.exception.UserNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IUserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private static final String USER_NOT_FOUND_EXCEPTION = "Usuario no encontrado";

    private final IUserRepository userRepository;
    private final IUserEntityMapper userMapper;

    @Override
    public UserModel createUser(UserModel user) {
        UserEntity userEntity = userRepository.save(userMapper.toEntity(user));
        return userMapper.toModel(userEntity);
    }

    @Override
    public UserModel findUserById(Long id) {
        UserEntity userEntity = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_EXCEPTION));
        return userMapper.toModel(userEntity);
    }

    @Override
    public Optional<UserModel> findUserByEmail(String email) {
        return userRepository.findByEmail(email).map(userMapper::toModel);
    }
}
