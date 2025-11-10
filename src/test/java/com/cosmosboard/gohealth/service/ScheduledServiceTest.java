package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.util.AppConstants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Test for ScheduledService")
public class ScheduledServiceTest {
    @InjectMocks
    private ScheduledService scheduledService;

    @Mock
    private DemandService demandService;

    @Nested
    @DisplayName("Test class for scheduleFixedRateTaskAsync")
    class ScheduleFixedRateTaskAsync {
        @Test
        public void given_whenScheduleFixedRateTaskAsync_thenAssertBody() {
            //Given
            Demand demand1 = Factory.createDemand();
            demand1.setId("1");
            Offer offer1 = Factory.createOffer();
            offer1.setId("1");
            offer1.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            List<Offer> offers1 = new ArrayList<>();
            offers1.add(offer1);
            demand1.setOffers(offers1);

            Demand demand2 = Factory.createDemand();
            demand2.setId("2");
            Offer offer2 = Factory.createOffer();
            offer2.setId("2");
            offer2.setStatus(AppConstants.OfferStatusEnum.WAITING);
            List<Offer> offers2 = new ArrayList<>();
            offers2.add(offer2);
            demand2.setOffers(offers2);

            List<Demand> demandList = new ArrayList<>();
            demandList.add(demand1);
            demandList.add(demand2);


            when(demandService.findWithEndDateWithin6Hours(AppConstants.DemandStatusEnum.APPROVED))
                    .thenReturn(demandList);

            // When
            scheduledService.scheduleFixedRateTaskAsync();

            // Then
            verify(demandService, times(1)).findWithEndDateWithin6Hours(AppConstants.DemandStatusEnum.APPROVED);
            verify(demandService, times(1)).save(demand1);
            verify(demandService, never()).save(demand2);
        }

    }
}
