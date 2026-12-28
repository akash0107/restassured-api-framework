package com.akashdebnath.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record User(Long id, String username, String firstName, String lastName, String email,
                   String password, String phone, Integer userStatus) {

    public User withEmail(String newEmail) {
        return new User(id, username, firstName, lastName, newEmail, password, phone, userStatus);
    }
}
