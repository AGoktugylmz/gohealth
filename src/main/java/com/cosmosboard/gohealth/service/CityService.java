package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.city.CreateCityRequest;
import com.cosmosboard.gohealth.dto.request.city.UpdateCityRequest;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.specification.CityFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.CityCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.CityRepository;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CityService {
    private final CityRepository cityRepository;

    private final MessageSourceService messageSourceService;

    /**
     * Count all cities.
     *
     * @return long
     */
    public long count() {
        return cityRepository.count();
    }

    /**
     * Find all cities.
     *
     * @return List of City
     */
    public List<City> findAll() {
        return cityRepository.findAll();
    }

    /**
     * Find all cities with pagination.
     *
     * @param cityCriteria       CityCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of City
     */
    public Page<City> findAll(CityCriteria cityCriteria, PaginationCriteria paginationCriteria) {
        return cityRepository.findAll(new CityFilterSpecification(cityCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find one city by ID.
     *
     * @param id String
     * @return City
     */
    public City findOneById(String id) {
        return cityRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("city_not_found")));
    }

    /**
     * Create new city from request.
     *
     * @param request CreateCityRequest
     * @return City
     */
    public City create(CreateCityRequest request) {
        if (cityRepository.existsByNameOrCode(request.getName(), request.getCode())) {
            log.error("City already exists: {} - {}", request.getCode(), request.getName());
            throw new BadRequestException(messageSourceService.get("city_already_exists"));
        }

        return cityRepository.save(City.builder()
            .name(request.getName())
            .code(request.getCode())
            .build());
    }

    /**
     * Update city by ID from request.
     *
     * @param id      String
     * @param request UpdateCategoryRequest
     * @return City
     */
    public City update(String id, UpdateCityRequest request) {
        City city = findOneById(id);

        if (cityRepository.existByNameOrCodeAndIdNotIdNot(request.getName(), request.getCode(), id)) {
            log.error("City already exists: {} - {}", request.getCode(), request.getName());
            throw new BadRequestException(messageSourceService.get("city_already_exists"));
        }

        if (request.getName() != null) {
            city.setName(request.getName());
        }

        if (request.getCode() != null) {
            city.setCode(request.getCode());
        }

        return cityRepository.save(city);
    }

    /**
     * Delete city by ID.
     *
     * @param id String
     */
    public void delete(String id) {
        cityRepository.delete(findOneById(id));
    }
}
