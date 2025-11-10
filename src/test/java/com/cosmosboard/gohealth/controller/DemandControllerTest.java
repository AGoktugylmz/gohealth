package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.demand.CreateDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.dto.request.offer.ConfirmOfferRequest;
import com.cosmosboard.gohealth.dto.response.demand.DemandPaginationResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.DemandCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.service.AddressService;
import com.cosmosboard.gohealth.service.CategoryService;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.DemandService;
import com.cosmosboard.gohealth.service.EmailService;
import com.cosmosboard.gohealth.service.LocationService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.OfferService;
import com.cosmosboard.gohealth.service.UserService;
import com.cosmosboard.gohealth.service.WebSocketCacheService;
import com.cosmosboard.gohealth.util.AppConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for DemandController")

public class DemandControllerTest {
    @InjectMocks
    private DemandController demandController;

    @Mock
    private MessageSourceService messageSourceService;

    @Mock
    private DemandService demandService;

    @Mock
    private UserService userService;

    @Mock
    private OfferService offerService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private LocationService locationService;

    @Mock
    private AddressService addressService;

    @Mock
    private EmailService emailService;

    @Mock
    private WebSocketCacheService webSocketCacheService;

    @Mock
    private CompanyService companyService;

    @Mock
    HttpServletRequest request;

    @BeforeEach
    public void before() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Nested
    @DisplayName("Test class for demand list scenarios")
    class ListTest {
        @Test
        void givenInvalidSortColumn_whenList_thenBadRequest() {
            // Given
            User user = Factory.createUser();

           when(messageSourceService.get("invalid_sort_column")).thenReturn("TEST");

            when(userService.getUser()).thenReturn(user);

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                demandController.list(
                        null, null, null, null,
                        null, null, null, null, null,
                        null, 1, 10, "invalidSortColumn", "desc"
                );
            });

            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenUserIdAndLocationsIdsAndAddressIdsAndCategoryIdsAndBeginDateAndEndDateAndCreateAtStartAndCreateAtEndAndStatusesAndQAndPageAndSizeAndSortByAndSort_whenList_thenAssertBody() {
            //Given
            String userId = "user123";
            List<String> locationIds = List.of("location1", "location2");
            List<String> addressIds = List.of("address1", "address2");
            List<String> categoryIds = List.of("category1", "category2");
            List<String> statuses = List.of("APPROVED", "WAITING");


            Demand demand = Factory.createDemand();
            List<Demand> demandList = List.of(demand);
            Page<Demand> demands = new PageImpl<>(demandList);

            User user = Factory.createUser();
            User LogInUser = Factory.createUser();

            when(userService.getUser()).thenReturn(LogInUser);
            when(demandService.findAll(any(DemandCriteria.class), any(PaginationCriteria.class)))
                    .thenReturn(demands);
            when(userService.findOneById(userId)).thenReturn(user);
            when(addressService.findOneByIdAndUserId(anyString(), anyString()))
                    .thenReturn(Factory.createAddress());
            when(locationService.findOneById(anyString()))
                    .thenReturn(Factory.createLocation());

            // When
            DemandPaginationResponse response = demandController.list(userId, locationIds, addressIds,
                    categoryIds, null, null, null, null
                    , statuses, null, 1, 10, "createdAt", "desc");

            // Then
            assertNotNull(response);

            assertEquals(1, response.getPage());
            assertEquals(1, response.getPages());
            assertEquals(1, response.getTotal());
            assertEquals(1, response.getItems().size());

            DemandResponse demandResponse = response.getItems().get(0);
            assertEquals(demand.getId(), demandResponse.getId());
            assertEquals(demand.getCategory().getId(), demandResponse.getCategory().getId());
            assertEquals(demand.getAddress().getId(), demandResponse.getAddress().getId());
            assertEquals(demand.getTitle(), demandResponse.getTitle());
            assertEquals(demand.getContent(), demandResponse.getContent());
        }
    }

    @Nested
    @DisplayName("Test class for demand list scenarios")
    class CreateTest {
        @Test
        public void givenCreateDemandRequest_whenCreate_thenAssertBody() {
            // Given
            CreateDemandRequest request = Factory.createCreateDemandRequest();
            Demand demand = Factory.createDemand();
            User user = demand.getUser();

            when(userService.getUser()).thenReturn(user);
            when(demandService.create(user.getId(), request)).thenReturn(demand);

            // When
            ResponseEntity<DemandResponse> response = demandController.create(request);

            // Then
            assertNotNull(response);
            assertNotNull(response.getBody());
            assertNull(response.getHeaders().getLocation());
            assertEquals(HttpStatus.CREATED, response.getStatusCode());

            verify(emailService, times(1)).sendDemandConfirmEmail(demand);
            verify(webSocketCacheService, times(1)).sendNotificationDemandCreated(demand);

        }
    }

    @Nested
    @DisplayName("Test class for demand show scenarios")
    class ShowTest {
        @Test
        void givenDemandId_whenShow_thenAssertBody() {
            // Given
            String demandId = "Test-ID";
            Demand demand = Factory.createDemand();
            when(demandService.findOneById(demandId)).thenReturn(demand);
            // When
            DemandResponse response = demandController.show(demandId);

            // Then
            assertNotNull(response);
            assertEquals(demand.getId(), response.getId());
            assertEquals(demand.getTitle(), response.getTitle());
            assertEquals(demand.getContent(), response.getContent());
            assertEquals(demand.getCategory().getId(), response.getCategory().getId());
            assertEquals(demand.getAddress().getId(), response.getAddress().getId());
        }
    }

    @Nested
    @DisplayName("Test class for demand update scenarios")
    class UpdateTest {
        @Test
        void givenDemandById_whenUpdateWithCheckDemandIsValidForAction_thenThrowBadRequestException() {
            // Given
            String demandId = "123";
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            User user = Factory.createUser();

            Demand demand = Factory.createDemand();
            demand.setId(demandId);
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);

            when(demandService.findOneByIdAndUserId(demandId, user.getId()))
                    .thenReturn(demand);
            when(userService.getUser()).thenReturn(user);

            // When-Then
            assertThrows(BadRequestException.class, () -> demandController.update(demandId, request));
        }

        @Test
        void givenDemandById_whenUpdateWithValidateDemandOffersWithNotAcceptedOrNotFinishedWithAcceptedOffer_thenThrowBadRequestException () {
            // Given
            String demandId = "123";
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            User user = Factory.createUser();

            Demand demand = Factory.createDemand();
            demand.setId(demandId);
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);

            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            demand.setOffers(List.of(offer));

            when(demandService.findOneByIdAndUserId(demandId, user.getId()))
                    .thenReturn(demand);
            when(userService.getUser()).thenReturn(user);
            when(messageSourceService.get("cannot_update_demand_because_offer_not_valid",
                    new String[]{demandId, AppConstants.OfferStatusEnum.ACCEPTED.name()}))
                    .thenReturn("TEST");
            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.update(demandId, request));

            // Then
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenDemandById_whenUpdateWithValidateDemandOffersWithNotAcceptedOrNotFinishedWithFinishedOffer_thenThrowBadRequestException () {
            // Given
            String demandId = "123";
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            User user = Factory.createUser();

            Demand demand = Factory.createDemand();
            demand.setId(demandId);
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);

            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.FINISHED);
            demand.setOffers(List.of(offer));

            when(demandService.findOneByIdAndUserId(demandId, user.getId()))
                    .thenReturn(demand);
            when(userService.getUser()).thenReturn(user);
            when(messageSourceService.get("cannot_update_demand_because_offer_finished",
                    new String[]{demandId, AppConstants.OfferStatusEnum.FINISHED.name()}))
                    .thenReturn("TEST");
            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.update(demandId, request));

            // Then
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenIdAndUpdateDemandRequest_whenUpdate_thenAssertBody() {
            // Given
            String demandId = "123";
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            User user = Factory.createUser();

            Demand demand = Factory.createDemand();
            demand.setId(demandId);
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);
            demand.getOffers().forEach(offer -> offer.setStatus(AppConstants.OfferStatusEnum.WAITING));

            when(demandService.findOneByIdAndUserId(demandId, user.getId()))
                    .thenReturn(demand);
            when(userService.getUser()).thenReturn(user);
            when(demandService.update(demandId, request))
                    .thenReturn(demand);

            // When
            DemandResponse response = demandController.update(demandId, request);

            // Then
            assertNotNull(response);
            assertEquals(demandId, response.getId());
            assertEquals(demand.getTitle(), response.getTitle());
            assertEquals(demand.getContent(), response.getContent());
        }
    }

    @Nested
    @DisplayName("Test class for demand delete scenarios")
    class DeleteTest {
        @Test
        void givenId_whenDeleteWithCheckDemandIsValidForAction_thenBadRequestException () {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setUser(user);
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(messageSourceService.get("cannot_update_demand_delete_it_first", new String[]{demand.getId()}))
                    .thenReturn("TEST");
            // When
            // Then
            assertThrows(BadRequestException.class, () -> demandController.delete(demand.getId()));

        }

        @Test
        void givenId_whenDeleteWithValidateDemandOffersWithNotAcceptedOrNotFinishedWithAcceptedOffer_thenBadRequestException () {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setUser(user);
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);

            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            demand.setOffers(List.of(offer));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(messageSourceService.get("cannot_update_demand_because_offer_not_valid",
                    new String[]{demand.getId(), AppConstants.OfferStatusEnum.ACCEPTED.name()}))
                    .thenReturn("TEST");
            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.delete(demand.getId()));
            // Then
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenDeleteWithValidateDemandOffersWithNotAcceptedOrNotFinishedWithFinishedOffer_thenBadRequestException () {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setUser(user);
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);

            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.FINISHED);
            demand.setOffers(List.of(offer));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(messageSourceService.get("cannot_update_demand_because_offer_finished",
                    new String[]{demand.getId(), AppConstants.OfferStatusEnum.FINISHED.name()}))
                    .thenReturn("TEST");
            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.delete(demand.getId()));
            // Then
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenDelete_thenSuccess() {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setUser(user);
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);
            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.WAITING);
            demand.setOffers(List.of(offer));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId("123", user.getId()))
                    .thenReturn(demand);
            doNothing().when(demandService).delete(demand);

            // When
            ResponseEntity<Void> response = demandController.delete("123");

            // Then
            verify(demandService, times(1)).findOneByIdAndUserId("123", user.getId());
            verify(demandService, times(1)).delete(demand);
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Test class for demand listOfferOfDemand scenarios")
    class ListOffersOfDemand {
        @Test
        void givenDemandId_whenListOffersOfDemand_thenAsserBody() {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("testDemandId");
            demand.setUser(user);
            Offer offer1 = Factory.createOffer();
            Offer offer2 = Factory.createOffer();
            demand.setOffers(Arrays.asList(offer1, offer2));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);

            // When
            List<OfferResponse> responseEntity = demandController.listOffersOfDemand("testDemandId");

            // Then
            assertNotNull(responseEntity);
            assertEquals(2, responseEntity.size());
            assertEquals(offer1.getId(), responseEntity.get(0).getId());
            assertEquals(offer2.getId(), responseEntity.get(1).getId());
    }
    }

    @Nested
    @DisplayName("Test class for demand confirm scenarios")
    class ConfirmTest {
        @Test
        void givenDemandIdAndOfferIdAndConfirmOfferRequest_whenConfirmWithOfferDoesNotBelongToDemand_thenBadRequestException() {
            // Given
            String demandID = "testDemandId";
            String offerId = "testOfferId";
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId(demandID);
            demand.setUser(user);
            Offer offer = Factory.createOffer();
            offer.setId("Offer123");
            demand.setOffers(List.of(offer));
            ConfirmOfferRequest request = Factory.createConfirmOfferRequest();

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demandID, user.getId())).thenReturn(demand);
            when(messageSourceService.get("offer_does_not_belong_demand", new String[]{offerId, demandID}))
                    .thenReturn("TEST");

            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.confirm(demandID, offerId, request));

            // Then
            verify(demandService, times(1)).findOneByIdAndUserId(eq(demandID), anyString());
            verify(messageSourceService, times(1)).get(eq("offer_does_not_belong_demand"), any(String[].class));
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenDemand_whenConfirmWithValidateDemandOffersWithNotAcceptedOrNotFinishedWithAcceptedOffer_thenBadRequestException() {
            // Given
            String demandID = "testDemandId";
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId(demandID);
            demand.setUser(user);
            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            demand.setOffers(List.of(offer));
            ConfirmOfferRequest request = Factory.createConfirmOfferRequest();

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demandID, user.getId())).thenReturn(demand);
            when(messageSourceService.get("cannot_update_demand_because_offer_not_valid",
                    new String[]{demandID, AppConstants.OfferStatusEnum.ACCEPTED.name()})).thenReturn("TEST");

            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.confirm(demandID, offer.getId(), request));

            // Then
            verify(demandService, times(1)).findOneByIdAndUserId(eq(demandID), anyString());
            verify(messageSourceService, times(1)).get(eq("cannot_update_demand_because_offer_not_valid"), any(String[].class));
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenDemand_whenConfirmWithValidateDemandOffersWithNotAcceptedOrNotFinishedWithFinishedOffer_thenBadRequestException() {
            // Given
            String demandID = "testDemandId";
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId(demandID);
            demand.setUser(user);
            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.FINISHED);
            demand.setOffers(List.of(offer));
            ConfirmOfferRequest request = Factory.createConfirmOfferRequest();

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demandID, user.getId())).thenReturn(demand);
            when(messageSourceService.get("cannot_update_demand_because_offer_finished",
                    new String[]{demandID, AppConstants.OfferStatusEnum.FINISHED.name()})).thenReturn("TEST");

            // When
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> demandController.confirm(demandID, offer.getId(), request));

            // Then
            verify(demandService, times(1)).findOneByIdAndUserId(eq(demandID), anyString());
            verify(messageSourceService, times(1)).get(eq("cannot_update_demand_because_offer_finished"), any(String[].class));
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenDemand_whenConfirm_thenAssertBody() {
            // Given
            String demandID = "testDemandId";
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId(demandID);
            demand.setUser(user);
            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.WAITING);
            demand.setOffers(List.of(offer));
            ConfirmOfferRequest request = Factory.createConfirmOfferRequest();

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demandID, user.getId())).thenReturn(demand);
            when(offerService.acceptOrReject(offer.getId(), request)).thenReturn(offer);

            // When
            OfferResponse response = demandController.confirm(demandID, offer.getId(), request);

            // Then
            verify(demandService, times(1)).findOneByIdAndUserId(eq(demandID), anyString());
            verify(offerService, times(1)).acceptOrReject(eq(offer.getId()), eq(request));

            assertEquals(AppConstants.OfferStatusEnum.WAITING.name(), response.getStatus());
            assertEquals(offer.getId(), response.getId());
        }
    }


    @Nested
    @DisplayName("Test class for demand complete scenarios")
    class CompleteTest {
        @Test
        void givenId_whenCompleteWithCannotCompleteDemandWithoutAccept_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);
            demand.setUser(user);

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(messageSourceService.get("cannot_complete_demand_without_accept_any_offer"))
                    .thenReturn("TEST");

            // When
            Executable response = () -> demandController.complete(demand.getId());

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenCompleteWithDemandIsFinished_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);
            demand.setUser(user);

            Offer finishedOffer = Factory.createOffer();
            finishedOffer.setStatus(AppConstants.OfferStatusEnum.FINISHED);
            demand.setOffers(List.of(finishedOffer));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(messageSourceService.get("already_finished_offer_for_this_demand"))
                    .thenReturn("TEST");

            // When
            Executable response = () -> demandController.complete(demand.getId());

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenCompleteWithThereIsNoAcceptedOffer_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);
            demand.setUser(user);
            demand.setOffers(List.of());

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId())).thenReturn(demand);
            when(messageSourceService.get("There_is_no_accepted_offer")).thenReturn("TEST");

            // When
            Executable response = () -> demandController.complete(demand.getId());

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
            verify(demandService, times(1)).findOneByIdAndUserId(demand.getId(), user.getId());
            verify(messageSourceService, times(1)).get("There_is_no_accepted_offer");
        }

        @Test
        void givenId_whenCompleteMoreThanAcceptOfferAskAdmin_thenBadRequestException() {
            //Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);
            demand.setUser(user);

            Offer acceptedOffer1 = Factory.createOffer();
            acceptedOffer1.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            Offer acceptedOffer2 = Factory.createOffer();
            acceptedOffer2.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            demand.setOffers(List.of(acceptedOffer1, acceptedOffer2));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(messageSourceService.get("more_than_one_accepted_offer_ask_admin"))
                    .thenReturn("TEST");

            // When
            Executable response = () -> demandController.complete(demand.getId());

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenComplete_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);
            demand.setUser(user);

            Offer acceptedOffer = Factory.createOffer();
            acceptedOffer.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            demand.setOffers(List.of(acceptedOffer));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId())).thenReturn(demand);

            // When
            ResponseEntity<Void> response = demandController.complete(demand.getId());

            // Then
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
            assertEquals(AppConstants.OfferStatusEnum.FINISHED, acceptedOffer.getStatus());
            verify(offerService, times(1)).save(acceptedOffer);
        }
    }

    @Nested
    @DisplayName("Test class for demand cancelDemand scenarios")
    class CancelDemandTest {
        @Test
        void givenId_whenCancelDemandWithDemandStatusIsNotApproved_thenBadRequestException() {
            // Given
            String demandId = "123";
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setStatus(AppConstants.DemandStatusEnum.WAITING);
            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demandId, user.getId())).thenReturn(demand);
            when(messageSourceService.get("cannot_send_cancel_request_to_non_approved_demand")).thenReturn("TEST");

            // When
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                demandController.cancelDemand(demandId);
            });

            // Then
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenCancelDemandWithFinishedOffer_thenBadRequestException() {
            // given
            String demandId = "123";
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);
            Offer offer = Factory.createOffer();
            Offer offer1 = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.FINISHED);
            offer1.setStatus(AppConstants.OfferStatusEnum.FINISHED);
            demand.setOffers(List.of(offer, offer1));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demandId, user.getId())).thenReturn(demand);
            when(messageSourceService.get("already_finished_offer_for_this_demand")).thenReturn("TEST");

            // when
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                demandController.cancelDemand(demandId);
            });
            // then
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenId_whenCancelDemand_thenAssertBody() {
            // given
            User user = Factory.createUser();
            Demand demand = Factory.createDemand();
            demand.setId("123");
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);
            Offer acceptedOffer = Factory.createOffer();
            acceptedOffer.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            Offer otherOffer = Factory.createOffer();
            otherOffer.setStatus(AppConstants.OfferStatusEnum.WAITING);
            demand.setOffers(List.of(acceptedOffer, otherOffer));

            when(userService.getUser()).thenReturn(user);
            when(demandService.findOneByIdAndUserId(demand.getId(), user.getId()))
                    .thenReturn(demand);
            when(offerService.save(otherOffer)).thenReturn(otherOffer);
            when(demandService.save(demand)).thenReturn(demand);

            // when
            DemandResponse response = demandController.cancelDemand(demand.getId());

            // then
            assertEquals(AppConstants.DemandStatusEnum.CANCELLED_REQUESTED, demand.getStatus());
            assertEquals(AppConstants.OfferStatusEnum.ACCEPTED, acceptedOffer.getStatus());
            assertEquals(AppConstants.OfferStatusEnum.CANCELLED, otherOffer.getStatus());
            assertNotNull(response);
            assertEquals(DemandResponse.convert(demand).getId(), response.getId());
            assertEquals(DemandResponse.convert(demand).getTitle(), response.getTitle());

        }
    }

}