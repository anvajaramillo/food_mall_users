package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.spi.persistence.IUserPersistencePort;
import com.food.mall.users.infrastructure.out.jpa.entity.UserEntity;
import com.food.mall.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IUserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private final IUserRepository userRepository;
    private final IUserEntityMapper userMapper;

    @Override
    public UserModel createUser(UserModel user) {
        UserEntity userEntity = userRepository.save(userMapper.toEntity(user));
        return userMapper.toModel(userEntity);
    }
}
