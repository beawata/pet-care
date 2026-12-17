package com.beawata.petcare.services;

import com.beawata.petcare.dto.RotinaDTO;
import com.beawata.petcare.entities.Pet;
import com.beawata.petcare.entities.Rotina;
import com.beawata.petcare.entities.User;
import com.beawata.petcare.repositories.PetRepository;
import com.beawata.petcare.repositories.RotinaRepository;
import com.beawata.petcare.services.exceptions.DatabaseException;
import com.beawata.petcare.services.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RotinaService {

    @Autowired
    private RotinaRepository rotinaRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private AuthService authService;

    //Método GET para listar todas as rotinas de um pet

    @Transactional(readOnly = true)

    public Page<RotinaDTO> findByPetIdPaged(Long petId, Pageable pageable) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet não encontrado"));
        authService.validateSelfOrAdmin(pet.getTutor().getId());

        Page<Rotina> list = rotinaRepository.findByPetId(petId, pageable);

        return list.map(x -> new RotinaDTO(x));

    }

    //Método GET para listar todas as rotinas
    @Transactional(readOnly = true)
    public Page<RotinaDTO> findAllPaged(Pageable pageable) {
        User user = authService.authenticated();
        Page<Rotina> list;

        if (user.hasRole("ROLE_ADMIN")) {
            list = rotinaRepository.findAll(pageable);
        } else {
            list = rotinaRepository.findByPetTutorId(user.getId(), pageable);
        }
        return list.map(x -> new RotinaDTO(x));
    }

    //Método GET para buscar uma rotina pelo id
    @Transactional(readOnly = true)
    public RotinaDTO findById(Long id) {
        Rotina rotina = rotinaRepository.getOne(id);
        authService.validateSelfOrAdmin(rotina.getPet().getTutor().getId());
        return new RotinaDTO(rotina);
    }

    //Método POST para adicionar uma rotina
    @Transactional
    public RotinaDTO save(RotinaDTO dto){
        Rotina entity = new Rotina();
        copyDtoToEntity(dto, entity);
        entity = rotinaRepository.save(entity);
        return new RotinaDTO(entity);
    }

    //Método PUT para atualizar uma rotina
    @Transactional
    public RotinaDTO update(RotinaDTO dto){
        try {
            Rotina entity = rotinaRepository.getOne(dto.getId());
            authService.validateSelfOrAdmin(entity.getPet().getTutor().getId());
            copyDtoToEntity(dto, entity);
            entity = rotinaRepository.save(entity);
            return new RotinaDTO(entity);
        }
        catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException(e.getMessage());
        }
    }

    //Método DELETE para deletar uma rotina
    @Transactional(propagation = Propagation.SUPPORTS)
    public void delete(Long id){
        Rotina entity = rotinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rotina não encontrada"));
        authService.validateSelfOrAdmin(entity.getPet().getTutor().getId());

        try {
            rotinaRepository.deleteById(id);
            rotinaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha de integridade referencial");
        }
    }

    private void copyDtoToEntity(RotinaDTO dto, Rotina entity) {
        entity.setAlimentacao(dto.getAlimentacao());
        entity.setData(dto.getData());
        entity.setObservacao(dto.getObservacao());
        entity.setPeso(dto.getPeso());

        Pet pet = petRepository.findById(dto.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet não encontrado"));
        authService.validateSelfOrAdmin(pet.getTutor().getId());
        entity.setPet(pet);
    }

}
