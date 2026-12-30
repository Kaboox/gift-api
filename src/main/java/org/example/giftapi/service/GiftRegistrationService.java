package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.GiftRepository;
import org.example.giftapi.repository.KidRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class GiftRegistrationService {

    private static final BigDecimal PRICE_THRESHOLD = new BigDecimal("100.00");
    private static final int BATCH_SIZE = 2000;

//    private static final String query = """
//        SELECT k.id, k.first_name, k.last_name, g.name AS gift_name, g.price AS gift_price
//        FROM kid k
//        LEFT JOIN gift g on g.kid_id = k.id
//        ORDER BY k.id ASC
//        LIMIT 1000
//""";

    private final JdbcTemplate jdbcTemplate;

    private final KidRepository kidRepository;
    private final GiftRepository giftRepository;

    private final TransactionTemplate transactionTemplate;

    @Transactional(readOnly = true)
    public void process() {
        long start = System.currentTimeMillis();
        int pageNumber = 0;
        int pageSize = 100;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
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

        long finish = System.currentTimeMillis();
        long timeElapsed = finish - start;
        System.out.println("Przetworzenie zajelo: " + timeElapsed);

    }

    public void processGift() {
        Integer lastId = 0;
        Pageable firstPage = PageRequest.of(0, BATCH_SIZE);

        while (true) {
            Integer currentLastId = lastId;

            Integer nextLastId = transactionTemplate.execute(status -> {
                List<Kid> kids = kidRepository.findByIdGreaterThanOrderByIdAsc(currentLastId, firstPage);
                if (kids.isEmpty()) {
                    return null;
                }

                for (Kid kid : kids) {
                    String summary = kid.getGifts().stream()
                            .filter(g -> g.getPrice() != null && g.getPrice().compareTo(PRICE_THRESHOLD) > 0)
                            .map(g -> g.getName() + " (" + g.getPrice() + " zl)")
                            .collect(Collectors.joining(", "));

                    if (!summary.isEmpty()) {
                        log.debug("Kid {} ({} {}) -> {}",
                                kid.getId(), kid.getFirstName(), kid.getLastName(), summary);
                    }
                }

                if (kids.size() < BATCH_SIZE) {
                    return null;
                }
                return kids.get(kids.size() - 1).getId();
            });

            if (nextLastId == null) {
                break;
            }
            lastId = nextLastId;
        }
    }



}
