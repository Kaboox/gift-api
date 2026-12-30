package org.example.giftapi.service.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.giftapi.service.GiftRegistrationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GiftRegistrationJob {

    private final GiftRegistrationService giftRegistrationService;

//    @Scheduled(cron = "${job.cron.gift-registration}")
//    public void startProcessing() {
//        log.info("Gift registration processing started");
//        giftRegistrationService.process();
//    }
}
