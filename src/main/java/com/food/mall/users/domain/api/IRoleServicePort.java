package com.food.mall.users.domain.api;

import com.food.mall.users.domain.model.RoleModel;

public interface IRoleServicePort {

    RoleModel getRoleById(Long id);
}
