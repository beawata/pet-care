package com.beawata.petcare.services;

import com.beawata.petcare.dto.PetDTO;
import com.beawata.petcare.entities.Especie;
import com.beawata.petcare.entities.Pet;
import com.beawata.petcare.entities.User;
import com.beawata.petcare.repositories.EspecieRepository;
import com.beawata.petcare.repositories.PetRepository;
import com.beawata.petcare.services.exceptions.DatabaseException;
import com.beawata.petcare.services.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private EspecieRepository especieRepository;

    @Autowired
    private AuthService authService;

    //Método GET para listar todos os pets
    @Transactional(readOnly = true)
    public Page<PetDTO> findAllPaged(Pageable pageable) {
        User user = authService.authenticated();
        Page<Pet> list;
        if (user.hasRole("ROLE_ADMIN")) {
           list = petRepository.findAll(pageable);
        } else {
            list = petRepository.findByTutorId(user.getId(), pageable);
        }

        //converter lista de pets em uma lista de PetDTO
        return list.map(x -> new PetDTO(x));
    }

    //Método GET para listar um pet pelo id
    @Transactional(readOnly = true)
    public PetDTO findById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet não encontrado"));
        authService.validateSelfOrAdmin(pet.getTutor().getId());
        return new PetDTO(pet);
    }

    //Método POST para salvar um pet
    @Transactional
    public PetDTO save(PetDTO dto) {
        Pet entity = new Pet();
        copyDtoToEntity(dto, entity);
        entity = petRepository.save(entity);
        return new PetDTO(entity);
    }

    //Método PUT para atualizar um pet
    @Transactional
    public PetDTO update(PetDTO dto) {
        try {
            Pet entity = petRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pet não encontrado"));
            authService.validateSelfOrAdmin(entity.getTutor().getId());
            copyDtoToEntity(dto, entity);
            entity = petRepository.save(entity);
            return new PetDTO(entity);
        }
        catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException(e.getMessage());
        }
    }


    //Método DELETE para deletar um pet
    @Transactional(propagation = Propagation.SUPPORTS)
    public void delete(Long id) {
        if (!petRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pet não encontrado");
        }
        try {
            authService.validateSelfOrAdmin(petRepository.findById(id).get().getTutor().getId());
            petRepository.deleteById(id);
        }
        catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha na integridade referencial");
        }
    }


    public void copyDtoToEntity(PetDTO dto, Pet entity) {
        entity.setNome(dto.getNome());
        entity.setDataNascimento(dto.getDataNascimento());
        entity.setMicrochip(dto.getMicrochip());

        Especie especie = especieRepository.getReferenceById(dto.getEspecieId());
        entity.setEspecie(especie);
    }
}
