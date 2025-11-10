package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.company.UpdateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.location.CreateLocationRequest;
import com.cosmosboard.gohealth.dto.request.location.UpdateLocationRequest;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.dto.response.location.LocationResponse;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.EmployeeService;
import com.cosmosboard.gohealth.service.LocationService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for CompanyController")
public class CompanyControllerTest {
    @InjectMocks
    private CompanyController companyController;

    @Mock
    private CompanyService companyService;

    @Mock
    private UserService userService;

    @Mock
    private LocationService locationService;

    @Mock
    private MessageSourceService messageSourceService;

    @Mock
    private EmployeeService employeeService;

    @Nested
    @DisplayName("Test class for Company createCompany scenarios")
    class CreateCompanyTest {
        @Test
        void givenCreateCompanyRequest_whenCreateCompany_thenAccessDeniedException() {
            // Given
            CreateCompanyRequest request = Factory.createCreateCompanyRequest();
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(messageSourceService.get("company_operation_not_allowed_with_multiple_owner_role"))
                    .thenReturn("Test Error Message");

            // When/Then
            assertThrows(AccessDeniedException.class, () -> companyController.createCompany(request));
            verify(userService, times(1)).getUser();
            verify(employeeService, times(1)).findByUserAndIsOwner(user, true);
            verify(messageSourceService, times(1)).get("company_operation_not_allowed_with_multiple_owner_role");
        }

        @Test
        void givenCreateCompanyRequest_whenCreateCompany_thenAssertBody () {
            // Given
            CreateCompanyRequest request = Factory.createCreateCompanyRequest();
            User user = Factory.createUser();
            Company company = Factory.createCompany();

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenThrow(NotFoundException.class);
            when(companyService.create(request)).thenReturn(company);


            // When
            ResponseEntity<CompanyResponse> response = companyController.createCompany(request);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(userService, times(1)).getUser();
            verify(employeeService, times(1)).findByUserAndIsOwner(user, true);
            verify(companyService, times(1)).create(request);
        }
    }

    @Nested
    @DisplayName("Test class for Company getCompany scenarios")
    class GetCompanyTest {
        @Test
        void givenId_whenGetCompany_thenBadRequestException() {
            // Given
            String companyId = "testCompanyId";
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            List<Employee> employeeList = new ArrayList<>();

            when(userService.getUser()).thenReturn(user);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(employeeService.findAllByUser(user)).thenReturn(employeeList);
            when(messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()}))
                    .thenReturn("Test Error Message");

            // When/Then
            assertThrows(BadRequestException.class, () -> companyController.getCompany(companyId));
            verify(userService, times(1)).getUser();
            verify(companyService, times(1)).findOneById(companyId);
            verify(employeeService, times(1)).findAllByUser(user);
            verify(messageSourceService, times(1)).get("company_does_not_belong_user", new String[]{companyId, user.getId()});
        }

        @Test
        void givenId_whenGetCompany_thenAssertBody () {
            // Given
            String companyId = "testCompanyId";
            Company company = Factory.createCompany();
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();
            employee.setCompany(company);
            List<Employee> employeeList = List.of(employee);


            when(userService.getUser()).thenReturn(user);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(employeeService.findAllByUser(user)).thenReturn(employeeList);

            // When
            CompanyResponse response = companyController.getCompany(companyId);

            // Then
            assertNotNull(response);
        }

    }

    @Nested
    @DisplayName("Test class for Company updateCompany scenarios")
    class UpdateCompanyTest {
        @Test
        void givenUpdateCompanyRequest_whenUpdateCompany_thenBadRequestException() {
            // Given
            String companyId = "testCompanyId";
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();
            Company company = Factory.createCompany();
            employee.setCompany(company);

            UpdateCompanyRequest request = Factory.createUpdateCompanyRequest();

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()}))
                    .thenReturn("TEST");

            // When
            Executable response = () -> companyController.updateCompany(companyId, request);

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());

        }

        @Test
        void givenUpdateCompanyRequest_whenUpdateCompany_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";
            UpdateCompanyRequest updateRequest = Factory.createUpdateCompanyRequest();

            User user = Factory.createUser();
            Employee ownerEmployee = Factory.createEmployee();
            Company company = Factory.createCompany();
            company.setId(companyId);
            ownerEmployee.setOwner(true);
            ownerEmployee.setCompany(company);
            user.setEmployees(List.of(ownerEmployee));

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(ownerEmployee);
            when(companyService.update(companyId, updateRequest)).thenReturn(company);

            // When
            CompanyResponse response = companyController.updateCompany(companyId, updateRequest);

            // Then
            assertNotNull(response);
        }
    }

    @Nested
    @DisplayName("Test class for Company getLocation scenarios")
    class GetLocationTest {
        @Test
        void givenCompanyId_whenGetLocation_thenBadRequestException() {
            // Given
            String companyId = "testCompanyId";
            User user = Factory.createUser();

            when(userService.getUser()).thenReturn(user);
            when(messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()}))
                    .thenReturn("TEST");

            // When
            Executable response = () -> companyController.getLocations(companyId);

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenCompanyId_whenGetLocation_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";

            User user = Factory.createUser();
            Company company = Factory.createCompany();
            company.setId(companyId);

            Employee employee = Factory.createEmployee();
            employee.setUser(user);
            employee.setCompany(company);

            List<Location> locations = List.of(Factory.createLocation(), Factory.createLocation());

            when(userService.getUser()).thenReturn(user);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(employeeService.findAllByUser(user)).thenReturn(List.of(employee));

            // When
            List<LocationResponse> locationResponses = companyController.getLocations(companyId);

            // Then
            assertNotNull(locationResponses);
        }
    }

    @Nested
    @DisplayName("Test class for Company createLocation scenarios")
    class CreateLocationTest {
        @Test
        void givenCompanyIdAndCreateLocationRequest_whenCreateLocation_thenBadRequestException() {
            // Given
            String companyId = "testCompanyId";
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();
            Company company = Factory.createCompany();
            employee.setCompany(company);

            CreateLocationRequest request = Factory.createCreateLocationRequest();

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()}))
                    .thenReturn("TEST");

            // When
            Executable response = () -> companyController.createLocation(companyId, request);

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenCompanyIdAndCreateLocationRequest_whenCreateLocation_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";
            CreateLocationRequest request = Factory.createCreateLocationRequest();

            User user = Factory.createUser();
            Company company = Factory.createCompany();
            company.setId(companyId);
            Location savedLocation = Factory.createLocation();

            Employee employee = Factory.createEmployee();
            employee.setUser(user);
            employee.setCompany(company);
            employee.setOwner(true);

            when(userService.getUser()).thenReturn(user);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(locationService.createLocationFromDto(request, company)).thenReturn(savedLocation);
            when(locationService.save(any(Location.class))).thenReturn(savedLocation);

            // When
            ResponseEntity<LocationResponse> response = companyController.createLocation(companyId, request);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
        }
    }

    @Nested
    @DisplayName("Test class for Company updateLocation scenarios")
    class UpdateLocationTest {
        @Test
        void givenCompanyIdAndLocationIdAndCreateLocationRequest_whenUpdateLocationWithCompanyNotBelongUser_thenBadRequestException() {
            // Given
            String companyId = "testCompanyId";
            String locationId = "valid_location_id";
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();
            Company company = Factory.createCompany();
            employee.setCompany(company);

            UpdateLocationRequest request = Factory.createUpdateLocationRequest();

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()}))
                    .thenReturn("TEST");

            // When
            Executable response = () -> companyController.updateLocation(companyId, locationId, request);

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenCompanyIdAndLocationIdAndCreateLocationRequest_whenUpdateLocationWithLocationNotBelongUser_thenBadRequestException() {
            // Given
            String companyId = "valid_company_id";
            String locationId = "valid_location_id";
            UpdateLocationRequest request = Factory.createUpdateLocationRequest();

            Company company = Factory.createCompany();
            Location location = Factory.createLocation();
            Employee employee = Factory.createEmployee();
            User user = Factory.createUser();

            company.setId(companyId);
            employee.setOwner(true);
            employee.setCompany(company);
            user.setEmployees(List.of(employee));

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(locationService.findOneById(locationId)).thenReturn(location);
            when(messageSourceService.get("location_does_not_belong_company",
                    new String[] {locationId, companyId})).thenReturn("TEST");

            // When & Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                companyController.updateLocation(companyId, locationId, request);
            });

            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenCompanyIdAndLocationIdAndCreateLocationRequest_whenUpdateLocation_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";
            String locationId = "valid_location_id";
            UpdateLocationRequest request = Factory.createUpdateLocationRequest();

            Company company = Factory.createCompany();
            Location location = Factory.createLocation();
            Employee employee = Factory.createEmployee();
            User user = Factory.createUser();

            company.setId(companyId);
            employee.setOwner(true);
            employee.setCompany(company);
            user.setEmployees(List.of(employee));

            company.setLocations(List.of(location));

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(locationService.findOneById(locationId)).thenReturn(location);
            when(locationService.updateLocationFromDto(request, location)).thenReturn(location);
            when(locationService.save(location)).thenReturn(location);

            // When
            LocationResponse response = companyController.updateLocation(companyId, locationId, request);

            // Then
            assertNotNull(response);
        }
    }

    @Nested
    @DisplayName("Test class for Company deleteLocation scenarios")
    class DeleteLocationTest {
        @Test
        void givenCompanyIdAndLocationIdAndCreateLocationRequest_whenDeleteLocationWithCompanyNotBelongUser_thenBadRequestException() {
            // Given
            String companyId = "testCompanyId";
            String locationId = "valid_location_id";
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();
            Company company = Factory.createCompany();
            employee.setCompany(company);

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()}))
                    .thenReturn("TEST");

            // When
            Executable response = () -> companyController.deleteLocation(companyId, locationId);

            // Then
            BadRequestException exception = assertThrows(BadRequestException.class, response);
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenCompanyIdAndLocationIdAndCreateLocationRequest_whenDeleteLocationWithLocationNotBelongUser_thenBadRequestException() {
            // Given
            String companyId = "valid_company_id";
            String locationId = "valid_location_id";

            Company company = Factory.createCompany();
            Location location = Factory.createLocation();
            Employee employee = Factory.createEmployee();
            User user = Factory.createUser();

            company.setId(companyId);
            employee.setOwner(true);
            employee.setCompany(company);
            user.setEmployees(List.of(employee));

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(locationService.findOneById(locationId)).thenReturn(location);
            when(messageSourceService.get("location_does_not_belong_company",
                    new String[] {locationId, companyId})).thenReturn("TEST");

            // When & Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                companyController.deleteLocation(companyId, locationId);
            });

            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenCompanyIdAndLocationIdAndCreateLocationRequest_whenDeleteLocation_thenAssertBody() {
            // Given
            String companyId = "valid_company_id";
            String locationId = "valid_location_id";

            Company company = Factory.createCompany();
            Location location = Factory.createLocation();
            User user = Factory.createUser();
            Employee employee = Factory.createEmployee();

            employee.setOwner(true);
            location.setId(locationId);
            company.setId(companyId);
            company.setLocations(List.of(location));

            employee.setUser(user);
            employee.setCompany(company);
            user.setEmployees(List.of(employee));

            when(userService.getUser()).thenReturn(user);
            when(employeeService.findByUserAndIsOwner(user, true)).thenReturn(employee);
            when(companyService.findOneById(companyId)).thenReturn(company);
            when(locationService.findOneById(locationId)).thenReturn(location);

            // When
            ResponseEntity<LocationResponse> response = companyController.deleteLocation(companyId, locationId);

            // Then
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        }
    }
}

