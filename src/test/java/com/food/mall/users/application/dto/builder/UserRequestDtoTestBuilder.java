package com.food.mall.users.application.dto.builder;

import com.food.mall.users.application.dto.request.UserRequestDto;

import java.time.LocalDate;

public class UserRequestDtoTestBuilder {

    private String name = "Ana";
    private String lastName = "Gómez";
    private String documentId = "1036654321";
    private String phoneNumber = "+573005698325";
    private LocalDate birthday = LocalDate.of(1995, 8, 20);
    private String email = "ana.gomez@mail.com";
    private String password = "MiClave123";

    private UserRequestDtoTestBuilder() {
    }

    public static UserRequestDtoTestBuilder aUserRequest() {
        return new UserRequestDtoTestBuilder();
    }

    public static UserRequestDtoTestBuilder anOwnerRequest() {
        return aUserRequest();
    }

    public static UserRequestDtoTestBuilder anUnderageOwnerRequest() {
        return aUserRequest().withBirthday(LocalDate.now().minusYears(15));
    }

    public static UserRequestDtoTestBuilder anInvalidRequest() {
        return aUserRequest()
                .withName("")
                .withDocumentId("12AB34")
                .withPhoneNumber("+57300123456789")
                .withEmail("correo-malo");
    }

    public UserRequestDtoTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public UserRequestDtoTestBuilder withLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserRequestDtoTestBuilder withDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public UserRequestDtoTestBuilder withPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public UserRequestDtoTestBuilder withBirthday(LocalDate birthday) {
        this.birthday = birthday;
        return this;
    }

    public UserRequestDtoTestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserRequestDtoTestBuilder withPassword(String password) {
        this.password = password;
        return this;
    }

    public UserRequestDto build() {
        return new UserRequestDto(name, lastName, documentId, phoneNumber, birthday, email, password);
    }

    public String toJson() {
        return """
                {
                  "name": %s,
                  "lastName": %s,
                  "documentId": %s,
                  "phoneNumber": %s,
                  "birthday": %s,
                  "email": %s,
                  "password": %s
                }
                """.formatted(
                quote(name), quote(lastName), quote(documentId), quote(phoneNumber),
                quote(birthday == null ? null : birthday.toString()), quote(email), quote(password));
    }

    private static String quote(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
