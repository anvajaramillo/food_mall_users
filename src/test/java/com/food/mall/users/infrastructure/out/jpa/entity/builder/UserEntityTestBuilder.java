package com.food.mall.users.infrastructure.out.jpa.entity.builder;

import com.food.mall.users.infrastructure.out.jpa.entity.RoleEntity;
import com.food.mall.users.infrastructure.out.jpa.entity.UserEntity;

import java.time.LocalDate;

public class UserEntityTestBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String lastName = "Gómez";
    private String documentId = "1036654321";
    private String phoneNumber = "+573005698325";
    private LocalDate birthday = LocalDate.of(1995, 8, 20);
    private String email = "ana.gomez@mail.com";
    private String password = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BWX4Z3b/Ln6xKjNQmTzGQx5cXq9W";
    private RoleEntity role = RoleEntityTestBuilder.anOwner().build();

    private UserEntityTestBuilder() {
    }

    public static UserEntityTestBuilder aUser() {
        return new UserEntityTestBuilder();
    }

    public static UserEntityTestBuilder anOwner() {
        return aUser();
    }

    public static UserEntityTestBuilder anEmployee() {
        return aUser()
                .withRole(RoleEntityTestBuilder.anEmployee().build());
    }

    public static UserEntityTestBuilder aClient() {
        return aUser()
                .withRole(RoleEntityTestBuilder.aClient().build());
    }

    public static UserEntityTestBuilder anAdministrator() {
        return aUser()
                .withRole(RoleEntityTestBuilder.anAdministrator().build());
    }

    public UserEntityTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public UserEntityTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public UserEntityTestBuilder withLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserEntityTestBuilder withDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public UserEntityTestBuilder withPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public UserEntityTestBuilder withBirthday(LocalDate birthday) {
        this.birthday = birthday;
        return this;
    }

    public UserEntityTestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserEntityTestBuilder withPassword(String password) {
        this.password = password;
        return this;
    }

    public UserEntityTestBuilder withRole(RoleEntity role) {
        this.role = role;
        return this;
    }

    public UserEntity build() {
        return UserEntity.builder()
                .id(id)
                .name(name)
                .lastName(lastName)
                .documentId(documentId)
                .phoneNumber(phoneNumber)
                .birthday(birthday)
                .email(email)
                .password(password)
                .role(role)
                .build();
    }
}
