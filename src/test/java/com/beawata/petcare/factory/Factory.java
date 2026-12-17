package com.beawata.petcare.factory;

import com.beawata.petcare.entities.Role;
import com.beawata.petcare.entities.User;

import java.time.LocalDate;

public class Factory {

    public static User createUser() {
        User user = new User(1L, "Maria", "maria@gmail.com", "988888888", LocalDate.parse("2000-01-01"), "123456");
        user.getRoles().add(new Role(1L, "ROLE_TUTOR"));
        return user;
    }


}
