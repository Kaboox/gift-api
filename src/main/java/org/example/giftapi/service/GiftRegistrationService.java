package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.KidRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GiftRegistrationService {

    private static final BigDecimal PRICE_THRESHOLD = new BigDecimal("100.00");

    private final JdbcTemplate jdbcTemplate;

    private final KidRepository kidRepository;

    @Transactional(readOnly = true)
    public void process() {
        int pageNumber = 0;
        int pageSize = 100;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
//        Set<Kid> batchedKids = kidRepository.findAll(pageable).stream()
//                .collect(Collectors.toSet());
        Page<Kid> kidPage;

        do {
            kidPage = kidRepository.findAll(pageable);
            for (Kid kid : kidPage) {
                int count = 0;
                Set<Gift> gifts = kid.getGifts();
                for (Gift gift : gifts) {
                    if (gift.getPrice().compareTo(PRICE_THRESHOLD) > 0) {
                        count++;
                    }
                }
                System.out.println(count);
            }
        } while (kidPage.hasNext());

    }

}
