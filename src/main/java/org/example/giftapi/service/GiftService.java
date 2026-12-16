package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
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
                .map(GiftDTO::fromEntity)
                .toList();
    }

    @Transactional
    public GiftDTO createGift(int kidId, CreateGiftCommand command) {
        Kid kid = kidRepository.findWithLockingById(kidId)
                .orElseThrow(() -> new GiftException("No kid with id: " + kidId + " found in db"));

        if (kid.getGifts().size() >= MAX_GIFTS_PER_KID) {
            throw new GiftException("Kid with id: " + kidId + " has 3 or more gift already");
        }

        Gift gift = command.toEntity();
        gift.setKid(kid);

        giftRepository.save(gift);
        return GiftDTO.fromEntity(gift);
    }

    @Transactional(readOnly = true)
    public GiftDTO getGift(int kidId, int id) {
        Gift gift = giftRepository.findByKidIdAndId(kidId, id)
                .orElseThrow(() -> new GiftException("No present found with id: " + id + " for kid: " + kidId));
        return GiftDTO.fromEntity(gift);
    }

    @Transactional
    public GiftDTO updateGift(int kidId, int id, UpdateGiftCommand command) {
        if (command == null) {
            throw new GiftException("UpdateGiftCommand cannot be null");
        }
        //TODO POPRAW
        Kid kid = kidRepository.findById(kidId)
                .orElseThrow(() -> new GiftException("No kid with id: " + kidId + " found in db"));

        Gift gift = new Gift();
        gift.setId(id);
        gift.setName(command.name());
        gift.setPrice(command.price());
        gift.setKid(kid);

        Gift savedGift = giftRepository.saveAndFlush(gift);
        return GiftDTO.fromEntity(savedGift);

    }

    @Transactional
    public void deleteGift(int kidId, int id) {
        long deletedCount = giftRepository.deleteByKidIdAndId(kidId, id);
        if (deletedCount == 0){
            throw new GiftException("No gift with id: " + id + " found for kid: " + kidId);
        }
    }


}
