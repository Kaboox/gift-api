package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.mapper.KidMapper;
import org.example.giftapi.search.KidSearchCriteria;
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

import static org.example.giftapi.mapper.KidMapper.mapFromCommand;
import static org.example.giftapi.mapper.KidMapper.mapToDTO;

@RequiredArgsConstructor
@Service
public class KidService {

    private final KidRepository kidRepository;

    @Transactional(readOnly = true)
    public Page<KidDTO> getAllKids(KidSearchCriteria criteria, Pageable pageable) {
//        Map<String, String> criteria = (searchCriteria == null) ? Map.of() : searchCriteria;
        Specification<Kid> spec = KidSpecs.from(criteria);

        return kidRepository.findAll(spec, pageable)
                .map(KidMapper::mapToDTO);
    }

    public KidDTO getKidById(int id) {
        return kidRepository.findById(id)
                .map(KidMapper::mapToDTO)
                .orElseThrow(() -> new GiftException("Cannot find a kid with provided id: " + id));
    }

    @Transactional
    public KidDTO create(CreateKidCommand command) {
        Kid savedKid = kidRepository.save(mapFromCommand(command));

        return mapToDTO(savedKid);
    }

    @Transactional
    public KidDTO updateKid(int id, UpdateKidCommand command) {
        Kid kidToSave = KidMapper.prepareForUpdate(command, id);
        return mapToDTO(kidRepository.saveAndFlush(kidToSave));
    }

    @Transactional
    public void deleteKid(int id) {
        Kid kid = kidRepository.findById(id)
                .orElseThrow(() -> new GiftException("Cannot find a kid with provided id: " + id));
        kidRepository.delete(kid);
    }
}
