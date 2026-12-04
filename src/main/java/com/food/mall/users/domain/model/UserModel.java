package com.food.mall.users.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UserModel {

    private Long id;
    private String name;
    private String lastName;
    private String documentId;
    private String phoneNumber;
    private LocalDate birthday;
    private String email;
    private String password;
    private RoleModel role;

}
