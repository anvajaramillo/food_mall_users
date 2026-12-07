package com.food.mall.users.domain.model.builder;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.RoleModel;

public class RoleModelTestBuilder {

    private Long id = Role.OWNER.getKey();
    private String name = "propietario";
    private String description = "Propietario de un restaurante";

    private RoleModelTestBuilder() {
    }

    public static RoleModelTestBuilder aRole() {
        return new RoleModelTestBuilder();
    }

    public static RoleModelTestBuilder anAdministrator() {
        return aRole().withId(Role.ADMINISTRATOR.getKey())
                .withName("administrador")
                .withDescription("Administrador de la plazoleta");
    }

    public static RoleModelTestBuilder anOwner() {
        return aRole();
    }

    public static RoleModelTestBuilder anEmployee() {
        return aRole().withId(Role.EMPLOYEE.getKey())
                .withName("empleado")
                .withDescription("Empleado de un restaurante");
    }

    public static RoleModelTestBuilder aClient() {
        return aRole().withId(Role.CLIENT.getKey())
                .withName("cliente")
                .withDescription("Cliente de la plazoleta");
    }

    public static RoleModelTestBuilder anAdmin() {
        return aRole().withId(Role.ADMINISTRATOR.getKey())
                .withName("cliente")
                .withDescription("Cliente de la plazoleta");
    }

    public RoleModelTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public RoleModelTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public RoleModelTestBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public RoleModel build() {
        return RoleModel.builder()
                .id(id)
                .name(name)
                .description(description)
                .build();
    }
}