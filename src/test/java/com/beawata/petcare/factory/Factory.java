package com.beawata.petcare.factory;

import com.beawata.petcare.entities.Especie;
import com.beawata.petcare.entities.Pet;
import com.beawata.petcare.entities.Role;
import com.beawata.petcare.entities.User;

import java.time.LocalDate;

public class Factory {

    public static User createUser() {
        User user = new User(1L, "Maria", "maria@gmail.com", "988888888", LocalDate.parse("2000-01-01"), "123456");
        user.getRoles().add(new Role(1L, "ROLE_TUTOR"));
        return user;
    }

    public static Especie createEspecie() {
        return new Especie(1L, "Cachorro", "Melhor amigo do homem");
    }

    public static Pet createPet() {
        Pet pet = new Pet(1L, "Thor", LocalDate.parse("2020-05-10"), "N/A");
        pet.setEspecie(createEspecie());
        pet.setTutor(createUser());
        return pet;
    }
}
