package com.beawata.petcare.repositories;

import com.beawata.petcare.entities.Rotina;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
public class RotinaRepositoryTests {

    @Autowired
    private RotinaRepository rotinaRepository;

    private Long existingPetId;
    private Long existingTutorId;
    private Long nonExistingId;

    @BeforeEach
    void setUp() {
        existingPetId = 1L;
        existingTutorId = 1L;
        nonExistingId = 1000L;
    }

    @Test
    public void findByPetIdShouldReturnOnlyRotinaFromGivenPet() {
        PageRequest pageRequest = PageRequest.of(0, 10);

        Page<Rotina> result = rotinaRepository.findByPetId(existingPetId, pageRequest);

        Assertions.assertFalse(result.isEmpty());
        result.forEach(rotina -> Assertions.assertEquals(existingPetId, rotina.getPet().getId()));
    }

    @Test
    public void findByPetIdShouldReturnEmptyPageWhenPetDoesNotExist() {
        PageRequest pageRequest = PageRequest.of(0, 10);

        Page<Rotina> result = rotinaRepository.findByPetId(nonExistingId, pageRequest);

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByPetTutorIdShouldReturnOnlyRotinasFromTutorPets() {
        PageRequest pageRequest = PageRequest.of(0, 10);

        Page<Rotina> result = rotinaRepository.findByPetTutorId(existingTutorId, pageRequest);

        Assertions.assertFalse(result.isEmpty());
        result.forEach(rotina -> Assertions.assertEquals(existingTutorId, rotina.getPet().getTutor().getId()));
    }

    @Test
    public void findByPetTutorIdShouldReturnEmptyPageWhenTutorDoesNotExist() {
        PageRequest pageRequest = PageRequest.of(0, 10);

        Page<Rotina> result = rotinaRepository.findByPetTutorId(nonExistingId, pageRequest);

        Assertions.assertTrue(result.isEmpty());
    }
}
