package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.district.CreateDistrictRequest;
import com.cosmosboard.gohealth.dto.request.district.UpdateDistrictRequest;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.specification.DistrictFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.DistrictCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.DistrictRepository;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DistrictService {
    private final DistrictRepository districtRepository;

    private final CityService cityService;

    private final MessageSourceService messageSourceService;

    /**
     * Find all districts from city.
     *
     * @param cityId String
     * @return List of District
     */
    public List<District> findAll(String cityId) {
        return districtRepository.findAllByCityId(cityId);
    }

    /**
     * Find all districts with pagination.
     *
     * @param districtCriteria   DistrictCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of District
     */
    public Page<District> findAll(DistrictCriteria districtCriteria, PaginationCriteria paginationCriteria) {
        return districtRepository.findAll(new DistrictFilterSpecification(districtCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find a district by id.
     *
     * @param id String
     * @return District
     */
    public District findOneById(String id) {
        return districtRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("district_not_found")));
    }

    /**
     * Find a district by ID and city ID.
     *
     * @param id     String
     * @param cityId String
     * @return District
     */
    public District findOneByIdAndCityId(String id, String cityId) {
        return districtRepository.findByIdAndCityId(id, cityId)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("district_not_found")));
    }

    /**
     * Create new district from request.
     *
     * @param request CreateDistrictRequest
     * @return District
     */
    @Transactional
    public District create(CreateDistrictRequest request) {
        if (districtRepository.existsByCityIdAndName(request.getCityId(), request.getName())) {
            log.error("District already exists: {} - City ID: {}", request.getName(), request.getCityId());
            throw new BadRequestException(messageSourceService.get("district_already_exists"));
        }

        return districtRepository.save(District.builder()
            .city(cityService.findOneById(request.getCityId()))
            .name(request.getName())
            .build());
    }

    /**
     * Update district from request.
     *
     * @param id      String
     * @param request UpdateDistrictRequest
     * @return District
     */
    @Transactional
    public District update(String id, UpdateDistrictRequest request) {
        District district = findOneById(id);
        City city = cityService.findOneById(request.getCityId() != null ? request.getCityId() :
            district.getCity().getId());

        if (districtRepository.existsByCityIdAndNameAndIdNot(request.getCityId(), request.getName(), id)) {
            log.error("District already exists: {} - City ID: {}", request.getName(), request.getCityId());
            throw new BadRequestException(messageSourceService.get("district_already_exists"));
        }

        if (request.getCityId() != null) {
            district.setCity(city);
        }

        if (request.getName() != null) {
            district.setName(request.getName());
        }

        return districtRepository.save(district);
    }

    /**
     * Delete district by ID.
     *
     * @param id String
     */
    public void delete(String id) {
        districtRepository.delete(findOneById(id));
    }
}
