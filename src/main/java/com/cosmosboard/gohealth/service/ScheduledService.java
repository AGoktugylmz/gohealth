package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.util.AppConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@EnableAsync
@EnableScheduling
@RequiredArgsConstructor
public class ScheduledService {
    private final DemandService demandService;

    @Async
    @Scheduled(cron = "0 * * * * ?", zone = "Europe/Paris")
    @Transactional
    public void scheduleFixedRateTaskAsync() {
        List<Demand> withEndDateWithin6Hours = demandService.findWithEndDateWithin6Hours(
                AppConstants.DemandStatusEnum.APPROVED);
        for (Demand d: withEndDateWithin6Hours) {
            List<Offer> offers = d.getOffers();
            if (!offers.isEmpty())
                for (Offer o: offers) {
                    log.info("Demand: {}, Offer: {}", d.getId(), o.getId());
                    if (o.getStatus() == AppConstants.OfferStatusEnum.ACCEPTED) {
                        d.setStatus(AppConstants.DemandStatusEnum.FINISHED);
                        d.setStatusMessage("Demand is automatically finished...");
                        demandService.save(d);
                        break;
                    }
                }
        }
    }
}