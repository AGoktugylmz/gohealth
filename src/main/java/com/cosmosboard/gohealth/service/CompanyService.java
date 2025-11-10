package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.company.UpdateCompanyRequest;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.specification.CompanyFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.CompanyCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.CompanyRepository;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static java.util.stream.Collectors.toList;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;

    private final CityService cityService;

    private final DistrictService districtService;

    private final EmployeeService employeeService;

    private final MessageSourceService messageSourceService;

    private final LocationService locationService;

    private final CategoryService categoryService;

    /**
     * Count all companies.
     *
     * @return long
     */
    public long count() {
        return companyRepository.count();
    }

    /**
     * Find all companies.
     *
     * @return List of companies
     */
    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    /**
     * Find all companies with pagination.
     *
     * @param companyCriteria CompanyCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of Company
     */
    public Page<Company> findAll(CompanyCriteria companyCriteria, PaginationCriteria paginationCriteria) {
        return companyRepository.findAll(new CompanyFilterSpecification(companyCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find one Company by ID.
     *
     * @param id String
     * @return Company
     */
    public Company findOneById(String id) {
        return companyRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("company_not_found")));
    }

    /**
     * Find one Company by City
     *
     * @param city City
     * @return A list of companies
     */
    public List<Company> findAllByCity(City city) {
        return companyRepository.findAllByCity(city);
    }

    /**
     * Create Company from request.
     *
     * @param request CreateCompanyRequest
     * @return Demand
     */
    @Transactional
    public Company create(CreateCompanyRequest request) {
        City city = cityService.findOneById(request.getCityId());
        District district = districtService.findOneById(request.getDistrictId());

        Company savedCompany = save(Company.builder()
                .city(city)
                .district(district)
                .name(request.getName())
                .description(request.getDescription())
                .taxOffice(request.getTax_office())
                .taxNumber(request.getTax_number())
                .address(request.getAddress())
                .build());
        if (request.getLocations() == null || request.getLocations().isEmpty()) {
            String message = messageSourceService.get("company_must_have_least_one", new String[]{"location"});
            log.error(message);
            throw new BadRequestException(message);
        }
        final List<Category> allCategoriesOfLocations = new ArrayList<>();
        List<Location> locations = request.getLocations().stream()
            .map(l -> {
                    List<Category> categories = listDuplicateUsingFilterAndSetAdd(l.getCategories()).stream()
                            .map(categoryService::findOneById).toList();
                    allCategoriesOfLocations.addAll(categories);
                    return Location.builder()
                            .name(l.getName())
                            .description(l.getDescription())
                            .isActive(l.isActive())
                            .city(city)
                            .district(district)
                            .company(savedCompany)
                            .categories(categories)
                            .build();
                }
            )
            .toList();
        savedCompany.getLocations().addAll(locations);
        locationService.saveAll(locations);
        if (request.getCategories() == null || request.getCategories().isEmpty()) {
            String message = messageSourceService.get("company_must_have_least_one", new String[]{"category"});
            log.error(message);
            throw new BadRequestException(message);
        }
        List<Category> categories = request.getCategories().stream()
                .map(categoryService::findOneById)
                .collect(toList());
        categories.addAll(allCategoriesOfLocations);
        categories = listDuplicateUsingFilterAndSetAdd(categories);
        savedCompany.getCategories().addAll(categories);
        return savedCompany;
    }

    /**
     * Removes duplicate elements from a list using a filter and HashSet.
     *
     * @param list The list from which duplicates will be removed
     * @param <T>  The type of elements in the list
     * @return A new list
     */
    private <T> List<T> listDuplicateUsingFilterAndSetAdd(List<T> list) {
        if (list != null) {
            Set<T> elements = new HashSet<>();
            return list.stream().filter(elements::add).toList();
        }
        return new ArrayList<>();
    }

    /**
     * Update Company from request.
     * @param id      String
     * @param request UpdateCompanyRequest
     * @return Company
     */
    public Company update(String id, UpdateCompanyRequest request) {
        Company company = findOneById(id);
        return save(updateCompanyFromRequest(company, request));
    }

    /**
     * Save Company from request.
     * @return Company
     */
    public Company save(Company company) {
        return companyRepository.save(company);
    }

    /**
     * Delete company by ID.
     *
     * @param id String
     */
    public void delete(String id) {
        companyRepository.delete(findOneById(id));
    }

    /**
     * Update company entity from request.
     *
     * @param company  Company
     * @param request UpdateCompanyRequest
     * @return Company
     */
    private Company updateCompanyFromRequest(Company company, UpdateCompanyRequest request) {
        if (request.getName() != null)
            company.setName(request.getName());

        if (request.getDescription() != null)
            company.setDescription(request.getDescription());

        if (request.getCityId() != null)
            company.setCity(cityService.findOneById(request.getCityId()));

        if (request.getDistrictId() != null)
            company.setDistrict(districtService.findOneById(request.getDistrictId()));

        if (request.getAddress() != null)
            company.setAddress(request.getAddress());

        if (request.getTax_office() != null)
            company.setTaxOffice(request.getTax_office());

        if (request.getTax_number() != null)
            company.setTaxNumber(request.getTax_number());

        if (request.getCategories() != null && !request.getCategories().isEmpty())
            company.setCategories(request.getCategories().stream().map(categoryService::findOneById).collect(toList()));

        return company;
    }
}
