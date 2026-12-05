package com.food.mall.users.infrastructure.out.jpa.entity.builder;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.infrastructure.out.jpa.entity.RoleEntity;

public class RoleEntityTestBuilder {

    private Long id = Role.OWNER.getKey();
    private String name = "propietario";
    private String description = "Propietario de un restaurante";

    private RoleEntityTestBuilder() {
    }

    public static RoleEntityTestBuilder aRole() {
        return new RoleEntityTestBuilder();
    }

    public static RoleEntityTestBuilder anAdministrator() {
        return aRole().withId(Role.ADMINISTRATOR.getKey())
                .withName("administrador")
                .withDescription("Administrador de la plazoleta");
    }

    public static RoleEntityTestBuilder anOwner() {
        return aRole();
    }

    public static RoleEntityTestBuilder anEmployee() {
        return aRole().withId(Role.EMPLOYEE.getKey())
                .withName("empleado")
                .withDescription("Empleado de un restaurante");
    }

    public static RoleEntityTestBuilder aClient() {
        return aRole().withId(Role.CLIENT.getKey())
                .withName("cliente")
                .withDescription("Cliente de la plazoleta");
    }

    public RoleEntityTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public RoleEntityTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public RoleEntityTestBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public RoleEntity build() {
        return RoleEntity.builder()
                .id(id)
                .name(name)
                .description(description)
                .build();
    }
}
