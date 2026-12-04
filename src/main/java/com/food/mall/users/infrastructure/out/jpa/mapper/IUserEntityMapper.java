package com.food.mall.users.infrastructure.out.jpa.mapper;

import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.infrastructure.out.jpa.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        unmappedSourcePolicy = ReportingPolicy.ERROR
)
public interface IUserEntityMapper {

    UserEntity toEntity(UserModel user);
    UserModel toModel(UserEntity user);
}
