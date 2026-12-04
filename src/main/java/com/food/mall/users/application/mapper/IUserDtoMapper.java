package com.food.mall.users.application.mapper;

import com.food.mall.users.application.dto.request.UserRequestDto;
import com.food.mall.users.application.dto.response.UserResponseDto;
import com.food.mall.users.domain.model.UserModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IUserDtoMapper {

    UserModel toModel(UserRequestDto user);

    @Mapping(target = "role", source = "role.name")
    UserResponseDto toResponse(UserModel user);
}
