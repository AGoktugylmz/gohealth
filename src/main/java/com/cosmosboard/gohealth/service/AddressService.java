package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.address.CreateAddressRequest;
import com.cosmosboard.gohealth.dto.request.address.UpdateAddressRequest;
import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.AddressFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.AddressCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.AddressRepository;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AddressService {
    private static final String ADDRESS_NOT_FOUND = "address_not_found";

    private final AddressRepository addressRepository;

    private final UserService userService;

    private final CityService cityService;

    private final DistrictService districtService;

    private final MessageSourceService messageSourceService;

    /**
     * Count all addresses.
     *
     * @return long
     */
    public long count() {
        return addressRepository.count();
    }

    /**
     * Find all addresses.
     *
     * @return List of Address
     */
    public List<Address> findAll() {
        return addressRepository.findAll();
    }

    /**
     * Find all addresses with pagination.
     *
     * @param addressCriteria    AddressCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of Address
     */
    public Page<Address> findAll(AddressCriteria addressCriteria, PaginationCriteria paginationCriteria) {
        return addressRepository.findAll(new AddressFilterSpecification(addressCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find one address by ID.
     *
     * @param id String
     * @return Address
     */
    public Address findOneById(String id) {
        return addressRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get(ADDRESS_NOT_FOUND)));
    }

    /**
     * Find one by ID and user ID.
     *
     * @param id     String
     * @param userId String
     * @return Address
     */
    public Address findOneByIdAndUserId(String id, String userId) {
        return addressRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get(ADDRESS_NOT_FOUND)));
    }

    /**
     * Create user address from request.
     *
     * @param userId  String
     * @param request CreateAddressRequest
     * @return Address
     */
    public Address create(String userId, CreateAddressRequest request) {
        User user = userService.findOneById(userId);
        City city = cityService.findOneById(request.getCityId());
        District district = districtService.findOneByIdAndCityId(request.getDistrictId(), city.getId());

        if (addressRepository.existsByNameAndUserId(request.getName(), user.getId())) {
            throw new BadRequestException(messageSourceService.get("address_name_already_exists"));
        }

        return addressRepository.save(Address.builder()
            .user(user)
            .name(request.getName())
            .city(city)
            .district(district)
            .address(request.getAddress())
            .build());
    }

    /**
     * Update user address from request.
     *
     * @param id      String
     * @param userId  String
     * @param request UpdateAddressRequest
     * @return Address
     */
    public Address update(String id, String userId, UpdateAddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get(ADDRESS_NOT_FOUND)));
        User user = userService.findOneById(userId);

        if (addressRepository.existsByNameAndNotUserId(request.getName(), user.getId())) {
            throw new BadRequestException(messageSourceService.get("address_name_already_exists"));
        }

        boolean cityChanged = false;
        if (request.getCityId() != null) {
            cityChanged = !address.getCity().getId().equals(request.getCityId());
            City city = cityService.findOneById(request.getCityId());
            address.setCity(city);
        }

        if (request.getDistrictId() != null) {
            District district = districtService.findOneByIdAndCityId(request.getDistrictId(),
                address.getCity().getId());
            address.setDistrict(district);
        } else {
            if (cityChanged) {
                throw new BadRequestException(messageSourceService.get("district_id_required"));
            }
        }

        if (request.getName() != null) {
            address.setName(request.getName());
        }

        if (request.getAddress() != null) {
            address.setAddress(request.getAddress());
        }

        return addressRepository.save(address);
    }

    /**
     * Delete user address by ID.
     *
     * @param id String
     */
    public void delete(String id) {
        addressRepository.delete(findOneById(id));
    }

    /**
     * Delete user address by ID and user ID.
     *
     * @param id     String
     * @param userId String
     */
    public void deleteByUserId(String id, String userId) {
        addressRepository.delete(findOneByIdAndUserId(id, userId));
    }
}
