package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.KidRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GiftRegistrationService {

    private final KidRepository kidRepository;

    @Transactional
    public void process() {
        Pageable pageable = PageRequest.of(0, 100);
        Set<Kid> batchedKids = kidRepository.findAll(pageable).stream()
                .collect(Collectors.toSet());

        for (Kid kid : batchedKids) {
            int count = 0;
            Set<Gift> gifts = kid.getGifts();
            for (Gift gift : gifts) {
                if (gift.getPrice().compareTo(new BigDecimal("100.00")) > 0) {
                    count++;
                }
            }
            System.out.println(count);
        }

    }

}
