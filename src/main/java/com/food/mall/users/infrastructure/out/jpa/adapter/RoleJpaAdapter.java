package com.food.mall.users.infrastructure.out.jpa.adapter;

import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.spi.persistence.IRolePersistencePort;
import com.food.mall.users.infrastructure.out.jpa.entity.RoleEntity;
import com.food.mall.users.infrastructure.out.jpa.exception.RoleNotFoundException;
import com.food.mall.users.infrastructure.out.jpa.mapper.IRoleEntityMapper;
import com.food.mall.users.infrastructure.out.jpa.repository.IRoleRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class RoleJpaAdapter implements IRolePersistencePort {

    private static final String ROLE_NOT_FOUND_EXCEPTION = "Role no encontrado";

    private final IRoleRepository roleRepository;
    private final IRoleEntityMapper roleMapper;

    @Override
    @Cacheable(value = "rolesById", key = "#id")
    public RoleModel getRoleById(Long id) {
        RoleEntity roleEntity = roleRepository.findById(id)
                .orElseThrow( () -> new RoleNotFoundException(ROLE_NOT_FOUND_EXCEPTION));
        return roleMapper.toModel(roleEntity);
    }
}
