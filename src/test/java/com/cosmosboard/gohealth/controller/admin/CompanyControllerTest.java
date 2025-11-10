package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.dto.request.company.CompanyOperationRequest;
import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.response.company.CompanyPaginationResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.CompanyCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for CompanyControllerTest")
public class CompanyControllerTest {
    @InjectMocks
    private CompanyController companyController;

    @Mock
    private CompanyService companyService;

    @Mock
    private MessageSourceService messageSourceService;

    @Mock
    private UserService userService;


    @Nested
    @DisplayName("Test class for Company List scenarios")
    public class ListTest {
        @Test
        void givenEmployeesAndQAndPageAndSizeAndSortByAndSort_whenListWithInvalidSortBy_thenBadRequestException(){
            // Given
            when(messageSourceService.get("invalid_sort_column"))
                    .thenReturn("dummy");
            // When
            Executable closureToTest = () -> companyController.list(null, null,
                    null, null, "InvalidSortBy", null);
            // Then
            assertThrows(BadRequestException.class, closureToTest);
        }

        @Test
        void givenEmployeesAndQAndPageAndSizeAndSortByAndSort_whenListWithInvalidEmployee_thenBadRequestException() {
            // Given
            List<String> invalidEmployees = Arrays.asList("invalidId1", "invalidId2");
            when(userService.findOneById(anyString())).thenThrow(NotFoundException.class);
            when(messageSourceService.get("invalid_employee"))
                    .thenReturn("dummy");

            // When
            Executable closureToTest = () -> companyController.list(invalidEmployees, null,
                    null, null, null, null);

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, closureToTest);
            assertEquals("dummy", exception.getMessage());
        }

        @Test
        void givenEmployeesAndQAndPageAndSizeAndSortByAndSort_whenList_thenAssertBody () {
            // Given
            Company company = Factory.createCompany();
            Page<Company> page = new PageImpl<>(List.of(company));
            when(companyService.findAll(any(CompanyCriteria.class), any(PaginationCriteria.class)))
                    .thenReturn(page);

            // When
            CompanyPaginationResponse companyResponse = companyController.list(null, null, null, null, null, null);

            // Then
            assertNotNull(companyResponse);
            assertEquals(1, companyResponse.getPage());
            assertEquals(1, companyResponse.getPages());
            assertEquals(1, companyResponse.getTotal());
            assertEquals(1, companyResponse.getItems().size());

            CompanyResponse companyItem = companyResponse.getItems().get(0);
            assertEquals(company.getId(), companyItem.getId());
        }

    }

    @Nested
    @DisplayName("Test class for Company show scenarios")
    public class ShowTest {
        @Test
        void givenId_whenShow_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";
            Company mockCompany = Factory.createCompany();

            when(companyService.findOneById(companyId)).thenReturn(mockCompany);

            // When
            CompanyResponse response = companyController.show(companyId);

            // Then
            assertNotNull(response);
            assertEquals(mockCompany.getId(), response.getId());
            assertEquals(mockCompany.getName(), response.getName());
            assertEquals(mockCompany.getDescription(), response.getDescription());
        }
    }

    @Nested
    @DisplayName("Test class for Company CreateCompany scenarios")
    public class CreateCompanyTest {
        @Test
        void givenCreateCompanyRequest_whenCreateCompany_thenAssertBody() {
            // Given
            CreateCompanyRequest createRequest = Factory.createCreateCompanyRequest(); // Create a valid request
            Company mockCompany = Factory.createCompany();

            when(companyService.create(createRequest)).thenReturn(mockCompany);

            // When
            ResponseEntity<CompanyResponse> response = companyController.createCompany(createRequest);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
            assertNotNull(response.getBody().getId());
            assertEquals(mockCompany.getName(), response.getBody().getName());
            assertEquals(mockCompany.getDescription(), response.getBody().getDescription());
        }
    }

    @Nested
    @DisplayName("Test class for Company UpdateStatus scenarios")
    public class UpdateStatusTest {
        @Test
        void givenIdAndStatus_whenUpdateStatus_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";
            String newStatus = "APPROVED";

            Company mockCompany = Factory.createCompany();

            when(companyService.findOneById(companyId)).thenReturn(mockCompany);
            when(companyService.save(any())).thenReturn(mockCompany);

            // When
            CompanyResponse response = companyController.updateStatus(companyId, newStatus);

            // Then
            assertNotNull(response);
            assertEquals(newStatus, response.getStatus());
        }
    }

    @Nested
    @DisplayName("Test class for Company UpdateStatus scenarios")
    public class CompanyOperationTest {
        @Test
        void givenCompanyOperationRequest_whenCompanyOperationWithAssignOperation_thenUserAssignedAsOwner() {
            // Given
            CompanyOperationRequest request = Factory.createCompanyOperationRequest();
            request.setOperation(String.valueOf(AppConstants.CompanyOperationEnum.ASSIGN));
            request.setOwner(true);
            request.setUserId("user123");
            request.setCompanyId("company456");

            User user = Factory.createUser();
            user.setId("user123");
            Company company = Factory.createCompany();
            company.setId("company456");

            when(userService.findOneById("user123")).thenReturn(user);
            when(companyService.findOneById("company456")).thenReturn(company);
            when(userService.assignUserToCompany(user, company, true)).thenReturn(user);

            // When
            UserResponse response = companyController.companyOperation(request);

            // Then
            assertEquals("user123", response.getId());
        }
        @Test
        void givenCompanyOperationRequest_whenCompanyOperationWithUnAssignOperation_thenUserUnAssignedAsOwner() {
            // Given
            CompanyOperationRequest request = Factory.createCompanyOperationRequest();
            request.setOperation(String.valueOf(AppConstants.CompanyOperationEnum.UNASSIGN));
            request.setOwner(true);
            request.setUserId("user123");
            request.setCompanyId("company456");

            User user = Factory.createUser();
            user.setId("user123");
            Company company = Factory.createCompany();
            company.setId("company456");

            when(userService.findOneById("user123")).thenReturn(user);
            when(companyService.findOneById("company456")).thenReturn(company);
            when(userService.unAssignUserFromCompany(user, company)).thenReturn(user);

            // When
           UserResponse response = companyController.companyOperation(request);

            // Then
            assertEquals("user123", response.getId());
        }
        @Test
        void givenCompanyOperationRequest_whenCompanyOperationWithUpdateOperation_thenUserUpdatedAsOwner() {
            // Given
            CompanyOperationRequest request = Factory.createCompanyOperationRequest();
            request.setOperation(String.valueOf(AppConstants.CompanyOperationEnum.UPDATE));
            request.setOwner(true);
            request.setUserId("user123");
            request.setCompanyId("company456");

            User user = Factory.createUser();
            user.setId("user123");
            Company company = Factory.createCompany();
            company.setId("company456");

            when(userService.findOneById("user123")).thenReturn(user);
            when(companyService.findOneById("company456")).thenReturn(company);
            when(userService.updateUserOwnerStatus(user, company, true)).thenReturn(user);

            // When
            UserResponse response = companyController.companyOperation(request);

            // Then
            assertEquals("user123", response.getId());
        }

    }
}


