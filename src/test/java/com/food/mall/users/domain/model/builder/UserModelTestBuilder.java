package com.food.mall.users.domain.model.builder;

import com.food.mall.users.domain.model.RoleModel;
import com.food.mall.users.domain.model.UserModel;

import java.time.LocalDate;

public class UserModelTestBuilder {

    public static final String RAW_PASSWORD = "MiClave123";
    public static final String ENCODED_PASSWORD = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BWX4Z3b/Ln6xKjNQmTzGQx5cXq9W";

    private Long id = null;
    private String name = "Ana";
    private String lastName = "Gómez";
    private String documentId = "1036654321";
    private String phoneNumber = "+573005698325";
    private LocalDate birthday = LocalDate.of(1995, 8, 20);
    private String email = "ana.gomez@mail.com";
    private String password = RAW_PASSWORD;
    private RoleModel role = null;

    private UserModelTestBuilder() {
    }

    public static UserModelTestBuilder aUser() {
        return new UserModelTestBuilder();
    }

    public static UserModelTestBuilder anOwner() {
        return aUser().withRole(RoleModelTestBuilder.anOwner().build());
    }

    public static UserModelTestBuilder anEmployee() {
        return aUser()
                .withRole(RoleModelTestBuilder.anEmployee().build());
    }

    public static UserModelTestBuilder aClient() {
        return aUser()
                .withRole(RoleModelTestBuilder.aClient().build());
    }

    public static UserModelTestBuilder anAdministrator() {
        return aUser()
                .withRole(RoleModelTestBuilder.anAdmin().build());
    }

    public static UserModelTestBuilder aSavedOwner() {
        return anOwner().withPassword(ENCODED_PASSWORD);
    }

    public UserModelTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public UserModelTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public UserModelTestBuilder withLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserModelTestBuilder withDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public UserModelTestBuilder withPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public UserModelTestBuilder withBirthday(LocalDate birthday) {
        this.birthday = birthday;
        return this;
    }

    public UserModelTestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserModelTestBuilder withPassword(String password) {
        this.password = password;
        return this;
    }

    public UserModelTestBuilder withRole(RoleModel role) {
        this.role = role;
        return this;
    }

    public UserModel build() {
        return UserModel.builder()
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
