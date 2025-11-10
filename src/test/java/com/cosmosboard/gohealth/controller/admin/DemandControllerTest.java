package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.dto.request.demand.ConfirmDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.dto.response.demand.DemandPaginationResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.specification.criteria.DemandCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.service.AddressService;
import com.cosmosboard.gohealth.service.CategoryService;
import com.cosmosboard.gohealth.service.DemandService;
import com.cosmosboard.gohealth.service.EmailService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.util.AppConstants;
import org.junit.jupiter.api.Assertions;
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
import java.util.ArrayList;
import java.util.List;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;


@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for DemandControllerTest")
class DemandControllerTest {
    @InjectMocks
    private DemandController demandController;

    @Mock
    private DemandService demandService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private AddressService addressService;

    @Mock
    private MessageSourceService messageSourceService;

    @Mock
    private EmailService emailService;

    @Nested
    @DisplayName("Test class for demand list scenarios")
    public class ListTest {
        @Test
        void givenUserIdAndAddressIdsAndCategoryIdsAndBeginDateAndEndDateAndCreatedAtStartAndCreatedAtEndAndStatusesAndQAndPageAndSizeAndSortByAndSort_whenListWithInvalidSortBy_thenThrowBadRequestException() {
            // Given
            when(messageSourceService.get("invalid_sort_column")).thenReturn("dummy");
            // When
            Executable closureToTest = () -> demandController.list(null, null,
                    null, null, null, null, null,
                    null, null, null, null, "InvalidSortBy", null);
            // Then
            assertThrows(BadRequestException.class, closureToTest);
        }
        @Test
        void givenUserIdAndAddressIdsAndCategoryIdsAndBeginDateAndEndDateAndCreatedAtStartAndCreatedAtEndAndStatusesAndQAndPageAndSizeAndSortByAndSort_whenListWithInvalidAddressIds_thenThrowBadRequestException() {
            // Given
            String userId = "user123";
            List<String> invalidAddressIds = List.of("invalid1", "invalid2");
            when(addressService.findOneByIdAndUserId("invalid1", userId))
                    .thenThrow(new NotFoundException("Address not found"));
            when(messageSourceService.get("invalid_address"))
                    .thenReturn("TEST Invalid Address");

            // When
            BadRequestException thrownException = assertThrows(BadRequestException.class, () -> {
                demandController.list(userId, invalidAddressIds, null, null, null,
                        null, null, null, null, 1, 20, "createdAt", "desc");
            });
            // Then
            assertEquals("TEST Invalid Address", thrownException.getMessage());
            verify(addressService, times(1))
                    .findOneByIdAndUserId("invalid1", userId);
        }
        @Test
        void givenUserIdAndAddressIdsAndCategoryIdsAndBeginDateAndEndDateAndCreatedAtStartAndCreatedAtEndAndStatusesAndQAndPageAndSizeAndSortByAndSort_whenListWithCategoryIds_thenThrowBadRequestException() {
            // given
            String categoryId = "invalidCategoryId";
            List<String> categoryIds = new ArrayList<>();
            categoryIds.add(categoryId);

            when(messageSourceService.get("invalid_category")).thenReturn("TEST Invalid Category");
            when(categoryService.findOneByIdAndActive(categoryId))
                    .thenThrow(new NotFoundException("Category not found"));

            // when
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                demandController.list(null, null, categoryIds, null, null, null, null, null, null, null, null, null, null);
            });

            // then
            assertEquals("TEST Invalid Category", exception.getMessage());
        }
        @Test
        void givenUserIdAndAddressIdsAndCategoryIdsAndBeginDateAndEndDateAndCreatedAtStartAndCreatedAtEndAndStatusesAndQAndPageAndSizeAndSortByAndSort_whenList_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            Page<Demand> page = new PageImpl<>(List.of(demand));
            when(demandService.findAll(any(DemandCriteria.class), any(PaginationCriteria.class)))
                    .thenReturn(page);
            String userId = "user123";
            List<String> addressIds = List.of("address1", "address2");
            List<String> statuses = List.of("APPROVED", "WAITING");

            // When
            DemandPaginationResponse response = demandController.list(userId, addressIds,
                    null, null, null, null, null,
                    statuses, "q", 1, 20, "createdAt", "desc");

            // Then
            Assertions.assertNotNull(response);
            assertEquals(1, response.getPage());
            assertEquals(1, response.getPages());
            assertEquals(1, response.getTotal());
            assertEquals(1, response.getItems().size());

            DemandResponse demandResponse = response.getItems().get(0);
            assertEquals(demand.getId(), demandResponse.getId());
            assertEquals(demand.getTitle(), demandResponse.getTitle());
            assertEquals(demand.getContent(), demandResponse.getContent());
            assertEquals(demand.getAddress().getId(), demandResponse.getAddress().getId());
            assertEquals(demand.getUser().getId(), demandResponse.getUser().getId());
            assertEquals(demand.getBeginDate(), demandResponse.getBeginDate());
            assertEquals(demand.getEndDate(), demandResponse.getEndDate());
        }
    }

    @Nested
    @DisplayName("Test class for demand show scenarios")
    public class ShowTest {
        @Test
        void givenID_whenShow_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            when(demandService.findOneById(demand.getId())).thenReturn(demand);

            // When
            DemandResponse response = demandController.show(demand.getId());

            // Then
            Assertions.assertNotNull(response);
            assertEquals(demand.getId(), response.getId());
            assertEquals(demand.getTitle(), response.getTitle());
            assertEquals(demand.getContent(), response.getContent());
            assertEquals(demand.getBeginDate(), response.getBeginDate());
            assertEquals(demand.getEndDate(), response.getEndDate());
            assertEquals(demand.getStatus().name(), response.getStatus());
            assertEquals(demand.getAddress().getId(), response.getAddress().getId());
        }
    }

    @Nested
    @DisplayName("Test class for demand create scenarios")
    public class UpdateTest {
        @Test
        void givenIdAndUpdateDemandRequest_whenUpdate_thenAssertBody() {
            // Given
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            Demand demand = Factory.createDemand();
            when(demandService.update(demand.getId(), request)).thenReturn(demand);

            // When
            DemandResponse response = demandController.update(demand.getId(), request);

            // Then
            Assertions.assertNotNull(response);
            assertEquals(demand.getId(), response.getId());
            assertEquals(demand.getTitle(), response.getTitle());
            assertEquals(demand.getContent(), response.getContent());
            assertEquals(demand.getBeginDate(), response.getBeginDate());
            assertEquals(demand.getEndDate(), response.getEndDate());
            assertEquals(demand.getStatus().name(), response.getStatus());
            assertEquals(demand.getAddress().getId(), response.getAddress().getId());
        }
    }

    @Nested
    @DisplayName("Test class for demand confirm scenarios")
    public class ConfirmTest {
        @Test
        void givenIdAndConfirmDemandRequest_whenConfirmWithStatusApproved_thenAssertBody() {
            // Given
            String demandId = "testDemandId";
            ConfirmDemandRequest request = Factory.createConfirmDemandRequest();
            Demand demand = Factory.createDemand();
            demand.setStatus(AppConstants.DemandStatusEnum.APPROVED);

            when(demandService.confirm(eq(demandId), eq(request))).thenReturn(demand);
            doNothing().when(emailService).sendDemandConfirmEmail(eq(demand));

            // When
            DemandResponse response = demandController.confirm(demandId, request);

            // Then
            verify(demandService, times(1)).confirm(eq(demandId), eq(request));
            verify(emailService, times(1)).sendDemandConfirmEmail(eq(demand));
            assertEquals(demand.getId(), response.getId());
            assertEquals("APPROVED", response.getStatus());
        }

        @Test
        void givenIdAndConfirmDemandRequest_whenConfirmWithStatusRejected_thenAssertBody() {
            // Given
            String demandId = "testDemandId";
            ConfirmDemandRequest request = Factory.createConfirmDemandRequest();
            Demand demand = Factory.createDemand();
            demand.setStatus(AppConstants.DemandStatusEnum.REJECTED);

            when(demandService.confirm(eq(demandId), eq(request))).thenReturn(demand);
            doNothing().when(emailService).sendDemandConfirmEmail(eq(demand));

            // When
            DemandResponse response = demandController.confirm(demandId, request);

            // Then
            verify(demandService, times(1)).confirm(eq(demandId), eq(request));
            verify(emailService, times(1)).sendDemandConfirmEmail(eq(demand));
            assertEquals(demand.getId(), response.getId());
            assertEquals("REJECTED", response.getStatus());
        }

    }

    @Nested
    @DisplayName("Test class for demand delete scenarios")
    public class DeleteTest {
        @Test
        void givenId_whenDelete_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            // When
            ResponseEntity<Void> response = demandController.delete(demand.getId());
            // Then
            Assertions.assertNotNull(response);
            Assertions.assertNull(response.getBody());
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        }
    }
}
