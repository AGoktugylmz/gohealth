package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.location.CreateLocationRequest;
import com.cosmosboard.gohealth.dto.request.location.UpdateLocationRequest;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static java.util.stream.Collectors.toList;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;

    private final MessageSourceService messageSourceService;

    private final CityService cityService;

    private final DistrictService districtService;

    private final CategoryService categoryService;

    /**
     * Find all
     * @return list of locations
     */
    public List<Location> findAll() {
        return locationRepository.findAll();
    }

    /**
     * Find one by ID.
     * @param id String id
     * @return Location
     */
    public Location findOneById(String id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(messageSourceService.get("location_not_found")));
    }

    /**
     * Save a Location entity to the database.
     *
     * @param location Location
     * @return Location
     */
    public Location save(Location location) {
        return locationRepository.save(location);
    }

    /**
     * Save a list of Location entities to the database.
     *
     * @param locations List of Locations
     * @return list of Location
     */
    public List<Location> saveAll(List<Location> locations) {
        return locationRepository.saveAll(locations);
    }

    /**
     * Create a Location entity from a DTO (Data Transfer Object) and associate it with a Company.
     *
     * @param request CreateLocationRequest
     * @param oneById Company
     * @return Location
     */
    public Location createLocationFromDto(CreateLocationRequest request, Company oneById) {
        return Location.builder()
                .company(oneById)
                .name(request.getName())
                .description(request.getDescription())
                .city(cityService.findOneById(request.getCityId()))
                .district(districtService.findOneById(request.getDistrictId()))
                .categories(request.getCategories().stream().map(categoryService::findOneById).toList())
                .isActive(request.isActive())
                .build();
    }

    /**
     * Update a Location entity's properties from a DTO (Data Transfer Object).
     *
     * @param request UpdateLocationRequest
     * @param oneById Location
     * @return Location
     */
    public Location updateLocationFromDto(UpdateLocationRequest request, Location oneById) {
        if (request.getName() != null) oneById.setName(request.getName());
        if (request.getDescription() != null) oneById.setDescription(request.getDescription());
        if (request.getCityId() != null) oneById.setCity(cityService.findOneById(request.getCityId()));
        if (request.getDistrictId() != null) oneById.setDistrict(districtService.findOneById(request.getDistrictId()));
        if (request.getIsActive() != null) oneById.setIsActive(request.getIsActive());
        if (request.getCategories() != null && !request.getCategories().isEmpty())
            oneById.setCategories(request.getCategories().stream().map(categoryService::findOneById).collect(toList()));
        return oneById;
    }

    /**
     * Delete a Location entity from the database.
     *
     * @param location Location
     */
    public void delete(Location location) {
        locationRepository.delete(location);
    }

    /**
     * Delete a Location entity from the database by its ID.
     *
     * @param id String
     */
    @Transactional
    public void deleteById(String id) {
        locationRepository.deleteById(id);
    }
}