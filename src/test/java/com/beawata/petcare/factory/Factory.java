package com.beawata.petcare.factory;

import com.beawata.petcare.entities.*;
import net.bytebuddy.asm.Advice;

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

    public static Rotina createRotina() {
        return new Rotina(1L, LocalDate.now(), 10.5, true, "Tudo bem", createPet());
    }

    public static User createTutor() {
        User tutor = new User(1L, "Maria", "maria@gmail.com", "988888888", LocalDate.parse("2000-01-01"), "123456");
        tutor.getRoles().add(new Role(1L, "ROLE_TUTOR"));
        return tutor;
    }

    public static User createAdmin() {
        User tutor = new User(2L, "Alex", "alex@gmail.com", "988888888", LocalDate.parse("2000-01-01"), "123456");
        tutor.getRoles().add(new Role(2L, "ROLE_ADMIN"));
        return tutor;
    }
}
