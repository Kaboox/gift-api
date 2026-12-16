package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.search.KidSpecs;
import org.example.giftapi.model.command.CreateKidCommand;
import org.example.giftapi.model.Kid;
import org.example.giftapi.model.dto.KidDTO;
import org.example.giftapi.model.command.UpdateKidCommand;
import org.example.giftapi.exception.GiftException;
import org.example.giftapi.repository.KidRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class KidService {

    private final KidRepository kidRepository;

    @Transactional(readOnly = true)
    public Page<KidDTO> getAllKids(Map<String, String> searchCriteria, Pageable pageable) {
        Map<String, String> criteria = (searchCriteria == null) ? Map.of() : searchCriteria;
        Specification<Kid> spec = KidSpecs.buildSpecification(criteria);

        return kidRepository.findAll(spec, pageable)
                .map(KidDTO::fromEntity);
    }

    public KidDTO getKidById(int id) {
        return KidDTO.fromEntity(kidRepository.findById(id)
                .orElseThrow(() -> new GiftException("Cannot find a kid with provided id: " + id)));
    }

    @Transactional
    public KidDTO create(CreateKidCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Cannot pass null Kid");
        }

        Kid savedKid = kidRepository.save(command.toEntity());

        return KidDTO.fromEntity(savedKid);
    }

    public KidDTO updateKid(int id, UpdateKidCommand command) {
        if (command == null) {
            throw new GiftException("UpdateKidCommand cannot be null");
        }
        Kid existingKid = kidRepository.findById(id)
                .orElseThrow(() -> new GiftException("No kid with id: " + id + " in db"));
        if (!Objects.equals(existingKid.getVersion(), command.version())) {
            throw new GiftException("Update rejected for kid: " + id + " - wrong version");
        }

        // pewnie logika prezentow ktora sa juz przypisane?

        Kid kidToSave = Kid.builder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .dateOfBirth(command.dateOfBirth())
                .version(command.version())
                .build();
        kidToSave.setId(id);

        Kid savedKid = kidRepository.saveAndFlush(kidToSave);
        return KidDTO.fromEntity(savedKid);
    }

    public void deleteKid(int id) {
//        if (!kidRepository.existsById(id)) {
//            throw new GiftException("Kid not found");
//        }
        // nie trzeba sprawdzac bo w nowych wersjach deleteById nic nie robi gdy nie ma zasobu? - idempotentnosc
        kidRepository.deleteById(id);
    }
}
