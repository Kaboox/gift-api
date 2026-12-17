package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.mapper.GiftMapper;
import org.example.giftapi.model.command.CreateGiftCommand;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.dto.GiftDTO;
import org.example.giftapi.model.command.UpdateGiftCommand;
import org.example.giftapi.repository.GiftRepository;
import org.example.giftapi.repository.KidRepository;
import org.example.giftapi.model.Kid;
import org.example.giftapi.exception.GiftException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.example.giftapi.mapper.GiftMapper.*;

@Service
@RequiredArgsConstructor
public class GiftService {
    private static final int MAX_GIFTS_PER_KID = 3;

    private final GiftRepository giftRepository;
    private final KidRepository kidRepository;

    @Transactional(readOnly = true)
    public List<GiftDTO> getAll(int kidId) {
        Kid kid = kidRepository.findById(kidId)
                .orElseThrow(() -> new GiftException("No kid with id: " + kidId + " found in db"));
        return kid.getGifts()
                .stream()
                .map(GiftMapper::mapToDto)
                .toList();
    }

    @Transactional
    public GiftDTO createGift(int kidId, CreateGiftCommand command) {
        Kid kid = kidRepository.findWithLockingById(kidId)
                .orElseThrow(() -> new GiftException("No kid with id: " + kidId + " found in db"));

        if (kid.getGifts().size() >= MAX_GIFTS_PER_KID) {
            throw new GiftException("Kid with id: " + kidId + " has " + MAX_GIFTS_PER_KID + " or more gifts already");
        }

        Gift gift = mapFromCommand(command);
        gift.setKid(kid);

        return mapToDto(giftRepository.save(gift));
    }

    @Transactional(readOnly = true)
    public GiftDTO getGift(int kidId, int id) {
        return giftRepository.findByKidIdAndId(kidId, id)
                .map(GiftMapper::mapToDto)
                .orElseThrow(() -> new GiftException("No gift found with id: " + id + " for kid: " + kidId));
    }

    @Transactional
    public GiftDTO updateGift(int kidId, int id, UpdateGiftCommand command) {
        Gift giftInDb = giftRepository.findByKidIdAndId(kidId, id)
                .orElseThrow(() -> new GiftException("No gift with id: " + id + " found in db for kid: " + kidId));

        Gift gift = GiftMapper.prepareForUpdate(command, giftInDb);
        return GiftMapper.mapToDto(giftRepository.saveAndFlush(gift));

    }

    @Transactional
    public void deleteGift(int kidId, int id) {
        long deletedCount = giftRepository.deleteByKidIdAndId(kidId, id);
        if (deletedCount == 0){
            throw new GiftException("No gift with id: " + id + " found for kid: " + kidId);
        }
        System.out.println(deletedCount);
    }

}
