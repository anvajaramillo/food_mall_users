package com.food.mall.users.application.dto.builder;

import com.food.mall.users.application.dto.response.UserResponseDto;

import java.time.LocalDate;

public class UserResponseDtoTestBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String lastName = "Gómez";
    private String documentId = "1036654321";
    private String phoneNumber = "+573005698325";
    private LocalDate birthday = LocalDate.of(1995, 8, 20);
    private String email = "ana.gomez@mail.com";
    private String role = "propietario";

    private UserResponseDtoTestBuilder() {
    }

    public static UserResponseDtoTestBuilder aUserResponse() {
        return new UserResponseDtoTestBuilder();
    }

    public static UserResponseDtoTestBuilder anOwnerResponse() {
        return aUserResponse();
    }

    public static UserResponseDtoTestBuilder anEmployeeResponse() {
        return aUserResponse().withRole("empleado").withBirthday(null);
    }

    public static UserResponseDtoTestBuilder aClientResponse() {
        return aUserResponse().withRole("cliente").withBirthday(null);
    }

    public UserResponseDtoTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public UserResponseDtoTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public UserResponseDtoTestBuilder withLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserResponseDtoTestBuilder withDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public UserResponseDtoTestBuilder withPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public UserResponseDtoTestBuilder withBirthday(LocalDate birthday) {
        this.birthday = birthday;
        return this;
    }

    public UserResponseDtoTestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserResponseDtoTestBuilder withRole(String role) {
        this.role = role;
        return this;
    }

    public UserResponseDto build() {
        return new UserResponseDto(id, name, lastName, documentId, phoneNumber, birthday, email, role);
    }
}
