package com.food.mall.users.infrastructure.out.jpa.mapper;

import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.infrastructure.out.jpa.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        unmappedSourcePolicy = ReportingPolicy.ERROR
)
public interface IRoleEntityMapper {

    RoleEntity toEntity(RoleModel role);
    RoleModel toModel(RoleEntity role);
}
