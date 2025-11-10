package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.company.UpdateCompanyRequest;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.specification.CompanyFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.CompanyRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for CompanyService")
public class CompanyServiceTest {
    @InjectMocks private CompanyService companyService;

    @Mock private CompanyRepository companyRepository;

    @Mock private MessageSourceService messageSourceService;

    @Mock private CityService cityService;

    @Mock private DistrictService districtService;

    @Mock private CategoryService categoryService;

    @Mock private LocationService locationService;

    @Nested
    @DisplayName("Test class for count scenarios")
    class CountTest {
        @Test
        void given_whenCount_thenAssertBody() {
            // Given
            when(companyRepository.count()).thenReturn(1L);

            // When
            long count = companyService.count();

            // Then
            assertEquals(1L, count);
        }
    }

    @Nested
    @DisplayName("Test class for findAll scenarios")
    class FindAllTest {
        @Test
        void given_whenFindAll_thenAssertBody() {
            // Given
            List<Company> expectedCompanies = new ArrayList<>();
            expectedCompanies.add(Factory.createCompany());
            expectedCompanies.add(Factory.createCompany());

            when(companyRepository.findAll()).thenReturn(expectedCompanies);

            // When
            List<Company> actualCompanies = companyService.findAll();

            // Then
            assertEquals(expectedCompanies.size(), actualCompanies.size());
        }
    }

    @Nested
    @DisplayName("Test class for findAll with pagination scenarios")
    class FindAllWithPaginationTest {
        @Test
        void givenCompanyCriteriaAndPaginationCriteria_whenFindAll_thenAssertBody() {
            // Given
            Company company = Factory.createCompany();
            Page<Company> page = new PageImpl<>(List.of(company));
            when(companyRepository.findAll(any(CompanyFilterSpecification.class),
                    any(Pageable.class))).thenReturn(page);
            // When
            Page<Company> result = companyService.findAll(null,
                    PaginationCriteria.builder().page(1).size(20).build());
            // Then
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals(1, result.getTotalPages());
            assertEquals(1, result.getContent().size());
            assertEquals(company.getName(), result.getContent().get(0).getName());
            assertEquals(company.getEmployees(), result.getContent().get(0).getEmployees());
        }
    }

    @Nested
    @DisplayName("Test class for findOneById scenarios")
    class FindOneByIdTest {
        @Test
        void givenId_whenFindOneById_thenAssertBody() {
            // Given
            Company company = Factory.createCompany();
            when(companyRepository.findById(any(String.class))).thenReturn(Optional.of(company));
            // When
            Company result = companyService.findOneById(company.getId());

            // Then
            assertNotNull(result);
            assertEquals(company, result);
            assertEquals(company.getId(), result.getId());
            assertEquals(company.getAddress(), result.getAddress());
            assertEquals(company.getStatus(), result.getStatus());
            assertEquals(company.getCreatedAt(), result.getCreatedAt());
            assertEquals(company.getUpdatedAt(), result.getUpdatedAt());
        }

        @Test
        void givenId_whenFindOneById_thenThrowNotFoundException() {
            // When
            Executable closureToTest = () -> companyService.findOneById("xxx");
            // Then
            assertThrows(NotFoundException.class, closureToTest);
            assertEquals(messageSourceService.get("demand_not_found"),
                    assertThrows(NotFoundException.class, closureToTest).getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for findAllByCity scenarios")
    class FindAllByCityTest {
        @Test
        void givenCity_whenFindAllByCity_thenAssertBody() {
            // Given
            City city = Factory.createCity();
            Company associatedCompany1 = Factory.createCompany();
            Company associatedCompany2 = Factory.createCompany();
            associatedCompany1.setCity(city);
            associatedCompany2.setCity(city);

            when(companyRepository.findAllByCity(city)).thenReturn(List.of(associatedCompany1, associatedCompany2));

            // When
            List<Company> resultCompanies = companyService.findAllByCity(city);

            // Then
            assertNotNull(resultCompanies);
            assertEquals(2, resultCompanies.size());
            assertTrue(resultCompanies.contains(associatedCompany1));
            assertTrue(resultCompanies.contains(associatedCompany2));
        }
    }

    @Nested
    @DisplayName("Test class for create scenarios")
    class CreateTest {
        @Test
        void givenCreateCompanyRequest_whenCreate_thenAssertBody() {
            // Given
            CreateCompanyRequest request = Factory.createCreateCompanyRequest();
            Company company = Factory.createCompany();
            request.setName(company.getName());
            request.setDescription(company.getDescription());
            request.setTax_number(company.getTaxNumber());
            request.setTax_office(company.getTaxOffice());
            request.setAddress(company.getAddress());


            when(cityService.findOneById(request.getCityId())).thenReturn(Factory.createCity());
            when(districtService.findOneById(request.getDistrictId())).thenReturn(Factory.createDistrict());
            when(categoryService.findOneById(any())).thenReturn(Factory.createCategory());
            when(companyService.save(any(Company.class))).thenReturn(company);

            // When
            Company createdCompany = companyService.create(request);

            // Then
            assertNotNull(createdCompany);
            assertEquals(request.getName(), createdCompany.getName());
            assertEquals(request.getDescription(), createdCompany.getDescription());
            assertEquals(request.getTax_office(), createdCompany.getTaxOffice());
            assertEquals(request.getTax_number(), createdCompany.getTaxNumber());
            assertEquals(request.getAddress(), createdCompany.getAddress());
        }

        @Test
        void givenCreateCompanyRequest_whenCreateWithNoLocation_thenThrowBadRequest() {
            // Given
            CreateCompanyRequest request = Factory.createCreateCompanyRequest();
            request.setLocations(null);

            when(cityService.findOneById(request.getCityId())).thenReturn(Factory.createCity());
            when(districtService.findOneById(request.getDistrictId())).thenReturn(Factory.createDistrict());
            when(messageSourceService.get("company_must_have_least_one", new String[]{"location"})).thenReturn("Test");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                companyService.create(request);
            });

            assertEquals("Test", exception.getMessage());
        }

        @Test
        void givenCreateCompanyRequest_whenCreateWithNoCategories_thenThrowBadRequest() {
            // Given
            CreateCompanyRequest request = Factory.createCreateCompanyRequest();
            Company company = Factory.createCompany();
            request.setCategories(null);

            when(cityService.findOneById(request.getCityId())).thenReturn(Factory.createCity());
            when(districtService.findOneById(request.getDistrictId())).thenReturn(Factory.createDistrict());
            when(categoryService.findOneById(any())).thenReturn(Factory.createCategory());
            when(companyService.save(any(Company.class))).thenReturn(company);
            when(messageSourceService.get("company_must_have_least_one", new String[]{"category"})).thenReturn("Test");


            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> {
                companyService.create(request);
            });

            assertEquals("Test", exception.getMessage());

        }
    }

    @Nested
    @DisplayName("Test class for update scenarios")
    class UpdateTest {
        @Test
        void givenIdAndUpdateCompanyRequest_whenUpdate_thenAssertBody() {
            // Given
            UpdateCompanyRequest request = Factory.createUpdateCompanyRequest();
            Company company = Factory.createCompany();
            request.setName(company.getName());
            request.setDescription(company.getDescription());
            request.setTax_number(company.getTaxNumber());
            request.setTax_office(company.getTaxOffice());
            request.setAddress(company.getAddress());

            when(companyRepository.findById(company.getId())).thenReturn(Optional.of(company));
            when(cityService.findOneById(request.getCityId())).thenReturn(Factory.createCity());
            when(districtService.findOneById(request.getDistrictId())).thenReturn(Factory.createDistrict());
            when(categoryService.findOneById(any())).thenReturn(Factory.createCategory());
            when(companyService.save(any(Company.class))).thenReturn(company);

            // When
            Company updatedCompany = companyService.update(company.getId(), request);

            // Then
            assertEquals(request.getName(), updatedCompany.getName());
            assertEquals(request.getDescription(), updatedCompany.getDescription());
            assertEquals(request.getAddress(), updatedCompany.getAddress());
            assertEquals(request.getTax_office(), updatedCompany.getTaxOffice());
            assertEquals(request.getTax_number(), updatedCompany.getTaxNumber());
        }
    }

    @Nested
    @DisplayName("Test class for save scenarios")
    class SaveTest {
        @Test
        void givenCompany_whenSave_ThenAssertBody() {
            Company savedCompany = Factory.createCompany();

            when(companyRepository.save(savedCompany)).thenReturn(savedCompany);

            // When
            Company result = companyService.save(savedCompany);

            // Then
            assertEquals(savedCompany, result);
            verify(companyRepository, times(1)).save(savedCompany);
        }
    }

    @Nested
    @DisplayName("Test class for delete scenarios")
    class DeleteTest {
        @Test
        void givenId_whenDelete_ThenAssertBody() {
            // Given
            Company company = Factory.createCompany();

            when(companyRepository.findById(company.getId())).thenReturn(java.util.Optional.of(company));

            // When
            companyService.delete(company.getId());

            // Then
            verify(companyRepository, times(1)).delete(company);
        }
    }
}
