package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.demand.ConfirmDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.CreateDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.specification.DemandFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.DemandRepository;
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
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;


@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for DemandService")
public class DemandServiceTest {
    @InjectMocks
    private DemandService demandService;

    @Mock
    private DemandRepository demandRepository;

    @Mock
    private UserService userService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private AddressService addressService;

    @Mock
    private MessageSourceService messageSourceService;

    @Nested
    @DisplayName("Test class for count scenarios")
    class CountTest {
        @Test
        void given_whenCount_thenAssertBody() {
            // Given
            when(demandRepository.count()).thenReturn(1L);
            // When
            Long count = demandService.count();
            // Then
            assertNotNull(count);
            assertEquals(1L, count);
        }
    }

    @Nested
    @DisplayName("Test class for findAll scenarios")
    class FindAllTest {
        @Test
        void given_whenFindAll_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            List<Demand> demands = List.of(demand);
            when(demandService.findAll()).thenReturn(demands);
            // When
            List<Demand> result = demandService.findAll();
            // Then
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(demand, result.get(0));
            assertEquals(demand.getId(), result.get(0).getId());
            assertEquals(demand.getUser().getId(), result.get(0).getUser().getId());
            assertEquals(demand.getCategory().getId(), result.get(0).getCategory().getId());
            assertEquals(demand.getTitle(), result.get(0).getTitle());
            assertEquals(demand.getContent(), result.get(0).getContent());
            assertEquals(demand.getCreatedAt(), result.get(0).getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.get(0).getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("Test class for findAll with pagination scenarios")
    class FindAllWithPaginationTest {
        @Test
        void givenDemandCriteriaAndPaginationCriteria_whenFindAllWithPagination_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            Page<Demand> page = new PageImpl<>(List.of(demand));
            when(demandRepository.findAll(any(DemandFilterSpecification.class),
                any(Pageable.class))).thenReturn(page);
            // When
            Page<Demand> result = demandService.findAll(null,
                PaginationCriteria.builder().page(1).size(20).build());
            // Then
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals(1, result.getTotalPages());
            assertEquals(1, result.getContent().size());
            assertEquals(demand, result.getContent().get(0));
            assertEquals(demand.getId(), result.getContent().get(0).getId());
            assertEquals(demand.getTitle(), result.getContent().get(0).getTitle());
            assertEquals(demand.getContent(), result.getContent().get(0).getContent());
            assertEquals(demand.getUser().getId(), result.getContent().get(0).getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getContent().get(0).getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getContent().get(0).getCategory().getId());
            assertEquals(demand.getStatus(), result.getContent().get(0).getStatus());
            assertEquals(demand.getCreatedAt(), result.getContent().get(0).getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getContent().get(0).getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("Test class for findOneById scenarios")
    class FindOneByIdTest {
        @Test
        void givenId_whenFindOneById_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            when(demandRepository.findById(any(String.class))).thenReturn(Optional.of(demand));
            // When
            Demand result = demandService.findOneById(demand.getId());
            // Then
            assertNotNull(result);
            assertEquals(demand, result);
            assertEquals(demand.getId(), result.getId());
            assertEquals(demand.getTitle(), result.getTitle());
            assertEquals(demand.getContent(), result.getContent());
            assertEquals(demand.getUser().getId(), result.getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getCategory().getId());
            assertEquals(demand.getStatus(), result.getStatus());
            assertEquals(demand.getCreatedAt(), result.getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getUpdatedAt());
        }

        @Test
        void givenId_whenFindOneById_thenThrowNotFoundException() {
            // When
            Executable closureToTest = () -> demandService.findOneById("xxx");
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("demand_not_found"),
                assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for findOneByIdAndUserId scenarios")
    class FindOneByIdAndUserIdTest {
        @Test
        void givenIdAndUserId_whenFindOneById_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            when(demandRepository.findOneByIdAndUserId(any(String.class), any(String.class)))
                .thenReturn(Optional.of(demand));
            // When
            Demand result = demandService.findOneByIdAndUserId(demand.getId(), demand.getUser().getId());
            // Then
            assertNotNull(result);
            assertEquals(demand, result);
            assertEquals(demand.getId(), result.getId());
            assertEquals(demand.getTitle(), result.getTitle());
            assertEquals(demand.getContent(), result.getContent());
            assertEquals(demand.getUser().getId(), result.getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getCategory().getId());
            assertEquals(demand.getStatus(), result.getStatus());
            assertEquals(demand.getCreatedAt(), result.getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getUpdatedAt());
        }

        @Test
        void givenIdAndUserId_whenFindOneByIdAndUserId_thenThrowNotFoundException() {
            // When
            Executable closureToTest = () -> demandService.findOneByIdAndUserId("xxx", "xxx");
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("demand_not_found"),
                assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for create scenarios")
    class CreateTest {
        @Test
        void givenUserIdAndCreateDemandRequest_whenCreate_thenAssertBody() {
            // Given
            CreateDemandRequest request = new CreateDemandRequest();
            Demand demand = Factory.createDemand();
            when(userService.findOneById(any())).thenReturn(demand.getUser());
            when(categoryService.findOneByIdAndActive(any())).thenReturn(demand.getCategory());
            when(addressService.findOneByIdAndUserId(any(), any())).thenReturn(demand.getAddress());
            when(demandRepository.save(any(Demand.class))).thenReturn(demand);
            // When
            Demand result = demandService.create(demand.getUser().getId(), request);
            // Then
            assertNotNull(result);
            assertEquals(demand, result);
            assertEquals(demand.getId(), result.getId());
            assertEquals(demand.getTitle(), result.getTitle());
            assertEquals(demand.getContent(), result.getContent());
            assertEquals(demand.getStatus(), result.getStatus());
            assertEquals(demand.getUser().getId(), result.getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getCategory().getId());
            assertEquals(demand.getCreatedAt(), result.getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("Test class for update scenarios")
    class UpdateTest {
        @Test
        void givenIdAndUserIdAndUpdateDemandRequest_whenUpdateWithUserId_thenAssertBody() {
            // Given
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            request.setTitle("New Title");
            request.setContent("New Content");
            String newCategoryId = "2";
            request.setCategoryId(newCategoryId);
            String newAddressId = "3";
            request.setAddressId(newAddressId);
            LocalDateTime newBeginDate = LocalDateTime.now();
            request.setBeginDate(newBeginDate.toString());
            LocalDateTime newEndDate = LocalDateTime.now().plusDays(1);
            request.setEndDate(newEndDate.toString());

            Demand demand = Factory.createDemand();
            String userId = demand.getUser().getId();
            String demandId = demand.getId();

            Category newCategory = Factory.createCategory();
            newCategory.setId(newCategoryId);
            when(categoryService.findOneByIdAndActive(newCategoryId)).thenReturn(newCategory);

            Address newAddress = Factory.createAddress();
            newAddress.setId(newAddressId);
            when(addressService.findOneByIdAndUserId(newAddressId, userId)).thenReturn(newAddress);

            when(demandRepository.findOneByIdAndUserId(demandId, userId)).thenReturn(Optional.of(demand));
            when(demandRepository.save(any(Demand.class))).thenReturn(demand);

            // When
            Demand result = demandService.update(demandId, userId, request);
            // Then
            assertNotNull(result);
            assertEquals(demand, result);
            assertEquals(demand.getId(), result.getId());
            assertEquals(demand.getTitle(), result.getTitle());
            assertEquals(demand.getContent(), result.getContent());
            assertEquals(demand.getStatus(), result.getStatus());
            assertEquals(demand.getUser().getId(), result.getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getCategory().getId());
            assertEquals(demand.getCreatedAt(), result.getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getUpdatedAt());
        }

        @Test
        void givenIdAndUserIdAndUpdateDemandRequest_whenUpdateWithoutUserId_thenAssertBody() {
            // Given
            UpdateDemandRequest request = new UpdateDemandRequest();
            Demand demand = Factory.createDemand();
            when(demandRepository.findById(demand.getId())).thenReturn(Optional.of(demand));
            when(demandRepository.save(any(Demand.class))).thenReturn(demand);
            // When
            Demand result = demandService.update(demand.getId(), request);
            // Then
            assertNotNull(result);
            assertEquals(demand, result);
            assertEquals(demand.getId(), result.getId());
            assertEquals(demand.getTitle(), result.getTitle());
            assertEquals(demand.getContent(), result.getContent());
            assertEquals(demand.getStatus(), result.getStatus());
            assertEquals(demand.getUser().getId(), result.getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getCategory().getId());
            assertEquals(demand.getCreatedAt(), result.getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getUpdatedAt());
        }

        @Test
        void givenIdAndUserIdAndUpdateDemandRequest_whenUpdateWithoutUserId_ThrowNotFoundException() {
            // Given
            UpdateDemandRequest request = Factory.createUpdateDemandRequest();
            // When
            Executable closureToTest = () -> demandService.update("xxx", request);
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("demand_not_found"),
                assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for confirm scenarios")
    class ConfirmTest {
        @Test
        void givenIdAndConfirmDemandRequest_whenConfirm_ThrowNotFoundException() {
            // Given
            ConfirmDemandRequest request = Factory.createConfirmDemandRequest();
            // When
            Executable closureToTest = () -> demandService.confirm("xxx", request);
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("demand_not_found"),
                assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
        @Test
        void givenIdAndConfirmDemandRequest_whenConfirm_thenAssertBody() {
            // Given
            ConfirmDemandRequest request = Factory.createConfirmDemandRequest();
            request.setStatus(AppConstants.DemandStatusEnum.FINISHED.name());
            request.setStatusMessage("");
            Demand demand = Factory.createDemand();
            when(demandRepository.findById(demand.getId())).thenReturn(Optional.of(demand));
            when(demandRepository.save(any(Demand.class))).thenReturn(demand);
            // When
            Demand result = demandService.confirm(demand.getId(), request);
            // Then
            assertNotNull(result);
            assertEquals(demand, result);
            assertEquals(demand.getId(), result.getId());
            assertEquals(demand.getTitle(), result.getTitle());
            assertEquals(demand.getContent(), result.getContent());
            assertEquals(demand.getStatus(), result.getStatus());
            assertEquals(demand.getUser().getId(), result.getUser().getId());
            assertEquals(demand.getAddress().getId(), result.getAddress().getId());
            assertEquals(demand.getCategory().getId(), result.getCategory().getId());
            assertEquals(demand.getCreatedAt(), result.getCreatedAt());
            assertEquals(demand.getUpdatedAt(), result.getUpdatedAt());
            assertEquals(AppConstants.DemandStatusEnum.FINISHED, result.getStatus());
            assertNull(result.getStatusMessage());
        }
    }

    @Nested
    @DisplayName("Test class for delete scenarios")
    class DeleteTest {
        @Test
        void given_whenDelete_thenAssertBody() {
            // Given
            Demand demand = Factory.createDemand();
            when(demandRepository.findById(demand.getId())).thenReturn(Optional.of(demand));
            doNothing().when(demandRepository).delete(demand);
            // When
            Executable closureToTest = () -> demandService.delete(demand.getId());
            // Then
            Assertions.assertDoesNotThrow(closureToTest);
        }

        @Test
        void given_whenDelete_thenThrowNotFoundException() {
            // Given
            Demand demand = Factory.createDemand();
            demand.setId(null);
            // When
            Executable closureToTest = () -> demandService.delete(demand.getId());
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("demand_not_found"),
                assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for findWithEndDateWithin6Hours scenarios ")
    class findWithEndDateWithin6Hours {
        @Test
        void givenStatus_whenFindWithEndDateWithin6Hours_thenAssertBody () {
            // Given
            List<Demand> expectedDemands = Arrays.asList(
                    Factory.createDemand(),
                    Factory.createDemand(),
                    Factory.createDemand()
            );
            when(demandRepository.findWithEndDateWithin6Hours(any(LocalDateTime.class), any(LocalDateTime.class),
                    eq(AppConstants.DemandStatusEnum.APPROVED))).thenReturn(expectedDemands);

            // When
            List<Demand> result = demandService.findWithEndDateWithin6Hours(AppConstants.DemandStatusEnum.APPROVED);

            // Then
            assertNotNull(result);
            assertEquals(expectedDemands, result);
            assertEquals(expectedDemands.size(), result.size());
            for (int i = 0; i < expectedDemands.size(); i++) {
                assertEquals(expectedDemands.get(i).getId(), result.get(i).getId());
                assertEquals(expectedDemands.get(i).getTitle(), result.get(i).getTitle());
                assertEquals(expectedDemands.get(i).getContent(), result.get(i).getContent());
                assertEquals(expectedDemands.get(i).getStatus(), result.get(i).getStatus());
                assertEquals(expectedDemands.get(i).getUser().getId(), result.get(i).getUser().getId());
                assertEquals(expectedDemands.get(i).getAddress().getId(), result.get(i).getAddress().getId());
                assertEquals(expectedDemands.get(i).getCategory().getId(), result.get(i).getCategory().getId());
                assertEquals(expectedDemands.get(i).getCreatedAt(), result.get(i).getCreatedAt());
                assertEquals(expectedDemands.get(i).getUpdatedAt(), result.get(i).getUpdatedAt());
            }
        }
    }
}
