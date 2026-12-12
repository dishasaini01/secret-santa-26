package com.dearstranger.scheduler;

import com.dearstranger.service.DataRetentionService;
import com.dearstranger.service.EmailDeliveryService;
import com.dearstranger.service.MatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ChristmasDeliveryScheduler {

    private static final Logger log = LoggerFactory.getLogger(ChristmasDeliveryScheduler.class);

    private final MatchingService matchingService;
    private final EmailDeliveryService emailDeliveryService;
    private final DataRetentionService dataRetentionService;

    public ChristmasDeliveryScheduler(
            MatchingService matchingService,
            EmailDeliveryService emailDeliveryService,
            DataRetentionService dataRetentionService
    ) {
        this.matchingService = matchingService;
        this.emailDeliveryService = emailDeliveryService;
        this.dataRetentionService = dataRetentionService;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval-ms:300000}")
    public void runLifecycleCycle() {
        try {
            matchingService.runMatching(false);
            emailDeliveryService.deliverPendingLetters(false);
            dataRetentionService.purgeExpiredData(false);
        } catch (Exception ex) {
            log.error("Error during Christmas delivery scheduler cycle", ex);
        }
    }
}
