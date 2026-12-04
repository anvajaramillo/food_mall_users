package com.food.mall.users.domain.usecase;

import com.food.mall.users.domain.api.IRoleServicePort;
import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.spi.persistence.IRolePersistencePort;

public class RoleUseCase implements IRoleServicePort {

    private final IRolePersistencePort rolePersistence;

    public RoleUseCase(IRolePersistencePort rolePersistence) {
        this.rolePersistence = rolePersistence;
    }

    @Override
    public RoleModel getRoleById(Long id) {
        return rolePersistence.getRoleById(id);
    }
}
