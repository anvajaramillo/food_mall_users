package com.food.mall.users.domain.spi.persistence;

import com.food.mall.users.domain.model.RoleModel;

public interface IRolePersistencePort {

    RoleModel getRoleById(Long id);
}
