package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.offer.AssignOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.ConfirmOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.CreateOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.UpdateOfferRequest;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatisticsResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatusInfo;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.OfferFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.CompanyRepository;
import com.cosmosboard.gohealth.repository.OfferRepository;
import com.cosmosboard.gohealth.util.AppConstants;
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
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for OfferService")
public class OfferServiceTest {
    @InjectMocks
    private OfferService offerService;

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private DemandService demandService;

    @Mock
    private CompanyService companyService;

    @Mock
    private MessageSourceService messageSourceService;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private CompanyRepository companyRepository;

    @Nested
    @DisplayName("Test class for count scenarios")
    class CountTest {
        @Test
        void given_whenCount_thenAssertBody() {
            // Given
            when(offerRepository.count()).thenReturn(1L);
            // When
            Long count = offerService.count();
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
            Offer offer = Factory.createOffer();
            List<Offer> offers = List.of(offer);
            when(offerRepository.findAll()).thenReturn(offers);
            // When
            List<Offer> result = offerService.findAll();
            // Then
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(offer, result.get(0));
            assertEquals(offer.getId(), result.get(0).getId());
            assertEquals(offer.getCreatedAt(), result.get(0).getCreatedAt());
            assertEquals(offer.getUpdatedAt(), result.get(0).getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("Test class for findAllPagination scenarios")
    class FindAllPaginationTest {
        @Test
        void givenOfferCriteriaAndPaginationCriteria_whenFindAllWithPagination_thenAssertBody() {
            // Given
            Offer offer = Factory.createOffer();
            Page<Offer> offers = new PageImpl<>(List.of(offer));
            when(offerRepository.findAll(any(OfferFilterSpecification.class),
                    any(Pageable.class))).thenReturn(offers);
            // When
            Page<Offer> result = offerService.findAll(null,
                    PaginationCriteria.builder().page(1).size(20).build());
            // Then
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals(1, result.getTotalPages());
            assertEquals(1, result.getContent().size());
            assertEquals(offer, result.getContent().get(0));
            assertEquals(offer.getId(), result.getContent().get(0).getId());
            assertEquals(offer.getCreatedAt(), result.getContent().get(0).getCreatedAt());
            assertEquals(offer.getUpdatedAt(), result.getContent().get(0).getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("Test class for findOneById scenarios")
    class FindOneByIdTest {
        @Test
        void givenId_whenFindOneById_thenAssertBody() {
            // Given
            Offer offer = Factory.createOffer();
            when(offerRepository.findById(any(String.class))).thenReturn(Optional.of(offer));
            // When
            Offer result = offerService.findOneById(offer.getId());
            // Then
            assertNotNull(result);
            assertEquals(offer, result);
            assertEquals(offer.getId(), result.getId());
            assertEquals(offer.getCreatedAt(), result.getCreatedAt());
            assertEquals(offer.getUpdatedAt(), result.getUpdatedAt());
        }

        @Test
        void givenId_whenFindOneById_thenThrowNotFoundException() {
            // When
            Executable closureToTest = () -> offerService.findOneById("xxx");
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("city_not_found"),
                    assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for create scenarios")
    class CreateTest {
        @Test
        void givenCreateOfferRequestAndDemand_whenCreate_thenAssertBody() {
            // Given
            CreateOfferRequest request = Factory.createCreateOfferRequest();
            BigDecimal price = BigDecimal.valueOf(100.0);
            request.setPrice(price);

            Offer offer = Factory.createOffer();
            offer.setPrice(request.getPrice());
            Company company = Factory.createCompany();
            Demand demand = Factory.createDemand();
            company.setId(offer.getCompany().getId());
            demand.setId(offer.getDemand().getId());

            when(companyService.findOneById(request.getCompanyId())).thenReturn(company);
            when(offerRepository.findAllByDemandIdAndCompanyId(request.getDemandId(), request.getCompanyId()))
                    .thenReturn(List.of());
            when(offerService.save(any(Offer.class))).thenReturn(offer);

            // When
            Offer result = offerService.create(request, demand);

            // Then
            assertNotNull(result);
            assertEquals(request.getPrice(), result.getPrice());
            assertEquals(company.getId(), result.getCompany().getId());
            assertEquals(demand.getId(), result.getDemand().getId());
        }

        @Test
        void givenCreateOfferRequestAndDemand_whenCreate_thenThrowBadRequestException() {
            // Given
            CreateOfferRequest request = Factory.createCreateOfferRequest();
            request.setCompanyId("companyId");
            request.setDemandId("demandId");
            BigDecimal price = BigDecimal.valueOf(100.0);
            request.setPrice(price);

            Company company = Factory.createCompany();
            Demand demand = Factory.createDemand();

            List<Offer> existingOffers = List.of(Factory.createOffer());
            when(companyService.findOneById(request.getCompanyId())).thenReturn(company);
            when(offerRepository.findAllByDemandIdAndCompanyId(request.getDemandId(), request.getCompanyId()))
                    .thenReturn(existingOffers);
            when(messageSourceService.get("offer_already_progress")).thenReturn("test");

            // When / Then
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> offerService.create(request, demand));

            assertEquals("test", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for findDemandOneById scenarios")
    class FindDemandOneByIdTest {
        @Test
        void givenString_whenFindDemandOneById_thenAssertBody() {
            // Given
            String demandId = "testDemandId";
            Demand mockDemand = Factory.createDemand();
            when(demandService.findOneById(demandId)).thenReturn(mockDemand);

            // When
            Demand result = offerService.findDemandOneById(demandId);

            // Then
            assertNotNull(result);
            assertEquals(mockDemand, result);
        }

    }

    @Nested
    @DisplayName("Test class for update scenarios")
    class UpdateTest {
        @Test
        void givenStringAndUpdateOfferRequestAndUser_whenUpdate_thenAssertBody() {
            // Given
            String offerId = "offer123";
            UpdateOfferRequest updateRequest = Factory.createUpdateOfferRequest();
            updateRequest.setCompanyId("companyId");
            updateRequest.setDemandId("demandId");
            updateRequest.setPrice(BigDecimal.valueOf(150.0));
            updateRequest.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);

            User user = Factory.createUser();

            Offer existingOffer = Factory.createOffer();
            existingOffer.setId(offerId);
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existingOffer));

            Company updatedCompany = Factory.createCompany();
            when(companyService.findOneById(updateRequest.getCompanyId())).thenReturn(updatedCompany);

            Demand updatedDemand = Factory.createDemand();
            when(demandService.findOneById(updateRequest.getDemandId())).thenReturn(updatedDemand);

            Offer savedOffer = Factory.createOffer();
            when(offerService.save(any())).thenReturn(savedOffer);
            when(offerService.update(offerId, updateRequest, user)).thenReturn(existingOffer);

            // When
            Offer result = offerService.update(offerId, updateRequest, user);

            // Then
            assertNotNull(result);
            assertEquals(offerId, result.getId());
            assertEquals(updatedCompany, result.getCompany());
            assertEquals(updatedDemand, result.getDemand());
            assertEquals(updateRequest.getPrice(), result.getPrice());
            assertEquals(updateRequest.getStatus(), result.getStatus());
            assertEquals(user, result.getUpdatedBy());
        }
    }

    @Nested
    @DisplayName("Test class for acceptOrReject scenarios")
    class AcceptOrRejectTest {
        @Test
        void givenStringAndConfirmOfferRequest_whenAcceptOrReject_thenAssertBody() {
            // Given
            String offerId = "offer123";
            ConfirmOfferRequest confirmRequest = Factory.createConfirmOfferRequest();
            confirmRequest.setStatus("ACCEPTED");

            Offer existingOffer = Factory.createOffer();
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existingOffer));

            Offer savedOffer = Factory.createOffer();
            when(offerService.save(any())).thenReturn(savedOffer);
            when(offerService.acceptOrReject(offerId, confirmRequest)).thenReturn(existingOffer);

            // When
            Offer result = offerService.acceptOrReject(offerId, confirmRequest);

            // Then
            assertNotNull(result);
            assertEquals(existingOffer.getId(), result.getId());
            assertEquals(AppConstants.OfferStatusEnum.ACCEPTED, result.getStatus());
        }

    }

    @Nested
    @DisplayName("Test class for delete scenarios")
    class DeleteTest {
        @Test
        void givenString_whenDelete_thenAssertBody() {
            // Given
            String offerId = "offer123";
            Offer existingOffer = Factory.createOffer();

            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existingOffer));

            // When & Then
            assertDoesNotThrow(() -> offerService.delete(offerId));
            verify(offerRepository, times(1)).delete(existingOffer);
        }
    }

    @Nested
    @DisplayName("Test class for save scenarios")
    class SaveTest {
        @Test
        void givenOffer_whenSave_thenAssertBody() {
            // Given
            Offer offerToSave = Factory.createOffer();
            Offer savedOffer = Factory.createOffer();

            when(offerRepository.save(offerToSave)).thenReturn(savedOffer);

            // When
            Offer result = offerService.save(offerToSave);

            // Then
            assertNotNull(result);
            assertEquals(savedOffer, result);
        }

    }

    @Nested
    @DisplayName("Test class for calculateOfferStatistics scenarios")
    class CalculateOfferStatisticsTest {
        @Test
        void givenCompanyAndInt_whenCalculateOfferStatistics_thenAssertBody() {
            // Given
            Company company = Factory.createCompany();
            int maxCategories = 3;

            long totalDemands = 10;
            long totalAcceptedOffers = 5;
            Offer offer = Factory.createOffer();
            offer.setStatus(AppConstants.OfferStatusEnum.ACCEPTED);
            OfferStatisticsResponse offerStatisticsResponse = Factory.createOfferStatisticsResponse();
            OfferStatusInfo statusInfo = Factory.createOfferStatusInfo();
            statusInfo.setCount(totalAcceptedOffers);
            statusInfo.setCategory(Arrays.asList("Category1", "Category2", "Category3"));
            offerStatisticsResponse.getMyOffers().put("Accepted", statusInfo);

            List<Offer> acceptedOffers = List.of(offer);
            when(offerRepository.countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.ACCEPTED))
                    .thenReturn(totalAcceptedOffers);
            when(offerRepository.findByCompanyAndStatus(company, AppConstants.OfferStatusEnum.ACCEPTED))
                    .thenReturn(acceptedOffers);
            when(demandService.count()).thenReturn(10L);

            // When
            OfferStatisticsResponse result = offerService.calculateOfferStatistics(company, maxCategories);

            // Then
            assertEquals(totalDemands, result.getDemands());
            assertEquals(totalAcceptedOffers, result.getMyOffers().get("Accepted").getCount());

            verify(offerRepository, times(1)).countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.ACCEPTED);
            verify(offerRepository, times(1)).findByCompanyAndStatus(company, AppConstants.OfferStatusEnum.ACCEPTED);
        }

    }

    @Nested
    @DisplayName("Test class for assignOfferToEmployee scenarios")
    class AssignOfferToEmployeeTest {
        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenAssignOfferToEmployee_thenAssertBody() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            Employee ownerEmployee = Factory.createEmployee();
            ownerEmployee.setOwner(true);
            ownerEmployee.setCompany(offer.getCompany());
            user.setEmployees(List.of(ownerEmployee));

            Employee otherEmployee = Factory.createEmployee();
            otherEmployee.setId(request.getEmployeeId());
            otherEmployee.setCompany(ownerEmployee.getCompany());
            otherEmployee.setOwner(false);

            ownerEmployee.getCompany().getEmployees().add(otherEmployee);

            when(employeeService.findByOneId(request.getEmployeeId())).thenReturn(otherEmployee);
            when(offerRepository.save(offer)).thenReturn(offer);

            // When
            OfferResponse result = offerService.assignOfferToEmployee(request, user, offer);

            // Then
            assertEquals(otherEmployee, offer.getEmployee());
            verify(offerRepository, times(1)).save(offer);
        }

        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenAssignOfferToEmployeeWithEmployeeIdRequired_thenBadRequestException() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            request.setEmployeeId(null);
            when(messageSourceService.get("employee_id_is_required")).thenReturn("Test");

            // When And Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                offerService.assignOfferToEmployee(request, user, offer);
            });

            assertEquals("Test", exception.getMessage());
        }

        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenAssignOfferToEmployeeWithNotAuthorizedOperationThisOffer_thenBadRequestException() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            request.setEmployeeId("employee123");
            when(messageSourceService.get("you_are_not_authorized_operation_this_offer", new String[]{request.getOperation()}))
                    .thenReturn("Test");

            // When And Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                offerService.assignOfferToEmployee(request, user, offer);
            });

            assertEquals("Test", exception.getMessage());
        }

        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenAssignOfferToEmployeeWithNotAuthorizedOperationThisEmployee_thenBadRequestException() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            Employee employee = Factory.createEmployee();
            employee.setOwner(true);
            employee.setCompany(offer.getCompany());
            user.setEmployees(List.of(employee));
            request.setEmployeeId("employee123");
            request.setOperation("assign");

            when(employeeService.findByOneId(request.getEmployeeId())).thenReturn(Factory.createEmployee());
            when(messageSourceService.get("you_are_not_authorized_operation_this_employee", new String[]{request.getOperation()}))
                    .thenReturn("Test");

            // When And Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                offerService.assignOfferToEmployee(request, user, offer);
            });

            assertEquals("Test", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for unAssignToOffer scenarios")
    class UnAssignToOfferTest {
        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenUnAssignToOfferWithEmployeeIsNotNull_thenAssertBody() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            Employee ownerEmployee = Factory.createEmployee();
            ownerEmployee.setOwner(true);
            ownerEmployee.setCompany(offer.getCompany());
            user.setEmployees(List.of(ownerEmployee));

            offer.setEmployee(ownerEmployee);

            when(offerRepository.save(offer)).thenReturn(offer);

            // When
            OfferResponse result = offerService.unAssignToOffer(request, user, offer);

            // Then
            assertNotNull(result);
            assertNull(offer.getEmployee());
        }

        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenUnAssignToOffer_thenThrowBadRequestException() {
            // Given
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            offer.setEmployee(null);


            AssignOfferRequest assignOfferRequest = Factory.createAssignOfferRequest();

            when(messageSourceService.get("you_are_not_authorized_operation_this_offer", new String[]{assignOfferRequest.getOperation()}))
                    .thenReturn("Some error message");

            // When and Then
            assertThrows(BadRequestException.class, () -> {
                offerService.unAssignToOffer(assignOfferRequest, user, offer);
            });
        }

    }

    @Nested
    @DisplayName("Test class for updateToOffer scenarios")
    class UpdateToOfferTest {
        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenUpdateToOffer_thenAssertBody() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            Employee ownerEmployee = Factory.createEmployee();
            ownerEmployee.setOwner(true);
            ownerEmployee.setCompany(offer.getCompany());
            user.setEmployees(List.of(ownerEmployee));

            offer.setEmployee(ownerEmployee);
            request.setUpdates(List.of("Update 1", "Update 2"));
            request.setStatus("COMPLETED");

            lenient().when(employeeService.findByOneId(request.getEmployeeId())).thenReturn(ownerEmployee);
            lenient().when(offerRepository.save(offer)).thenReturn(offer);

            // When
            OfferResponse result = offerService.updateToOffer(request, user, offer);

            // Then
            assertNotNull(result);
        }

        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenUpdateToOfferWithNotAuthorizedOffer_thenAssertBody() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            Employee employee = Factory.createEmployee();
            employee.setOwner(true);
            employee.setCompany(offer.getCompany());
            user.setEmployees(List.of(employee));
            request.setEmployeeId("employee123");
            request.setOperation("assign");

            when(employeeService.findByOneId(request.getEmployeeId())).thenReturn(Factory.createEmployee());
            when(messageSourceService.get("you_are_not_authorized_operation_this_employee", new String[]{request.getOperation()}))
                    .thenReturn("Test");

            // When And Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                offerService.updateToOffer(request, user, offer);
            });

            assertEquals("Test", exception.getMessage());
        }

        @Test
        void givenAssignOfferRequestAndUserAndOffer_whenUpdateToOfferWithNotAuthorizedEmployee_thenAssertBody() {
            // Given
            AssignOfferRequest request = Factory.createAssignOfferRequest();
            User user = Factory.createUser();
            Offer offer = Factory.createOffer();
            request.setEmployeeId("employee123");
            request.setOperation("someOperation");

            when(messageSourceService.get("you_are_not_authorized_operation_this_offer", new String[]{request.getOperation()}))
                    .thenReturn("Test");

            // When And Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                offerService.updateToOffer(request, user, offer);
            });

            assertEquals("Test", exception.getMessage());
        }
    }
}
