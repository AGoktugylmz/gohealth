package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.demand.ConfirmDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.CreateDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.DemandFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.DemandCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.DemandRepository;
import com.cosmosboard.gohealth.util.AppConstants;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DemandService {
    private static final int HOURS_FROM_NOW = 6;

    private final DemandRepository demandRepository;

    private final UserService userService;

    private final CategoryService categoryService;

    private final AddressService addressService;

    private final MessageSourceService messageSourceService;

    /**
     * Count all demands.
     * @return long
     */
    public long count() {
        return demandRepository.count();
    }

    /**
     * Find all demands.
     * @return List of Demand
     */
    public List<Demand> findAll() {
        return demandRepository.findAll();
    }

    /**
     * Find all demands with pagination.
     * @param demandCriteria     DemandCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of Address
     */
    public Page<Demand> findAll(DemandCriteria demandCriteria, PaginationCriteria paginationCriteria) {
        return demandRepository.findAll(new DemandFilterSpecification(demandCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find one demand by ID.
     * @param id String
     * @return Demand
     */
    public Demand findOneById(String id) {
        return demandRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("demand_not_found")));
    }

    /**
     * Find one demand by ID.
     * @param id String
     * @return Demand
     */
    public Demand findOneByIdAndUserId(String id, String userId) {
        return demandRepository.findOneByIdAndUserId(id, userId)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("demand_not_found")));
    }

    /**
     * Create user demand from request.
     * @param userId  String
     * @param request CreateDemandRequest
     * @return Demand
     */
    public Demand create(String userId, CreateDemandRequest request) {
        User user = userService.findOneById(userId);
        Category category = categoryService.findOneByIdAndActive(request.getCategoryId());
        Address address = addressService.findOneByIdAndUserId(request.getAddressId(), userId);
        return save(Demand.builder()
            .user(user)
            .category(category)
            .address(address)
            .title(request.getTitle())
            .content(request.getContent())
            .beginDate(request.getBeginDate() != null ? LocalDateTime.parse(request.getBeginDate()) : null)
            .endDate(request.getBeginDate() != null ? LocalDateTime.parse(request.getEndDate()) : null)
            .status(AppConstants.DemandStatusEnum.APPROVED)
            .build());
    }

    /**
     * Update user demand from request.
     * @param id      String
     * @param userId  String
     * @param request UpdateDemandRequest
     * @return Demand
     */
    public Demand update(String id, String userId, UpdateDemandRequest request) {
        Demand demand = findOneByIdAndUserId(id, userId);
        return save(updateDemandFromRequest(demand, request));
    }

    /**
     * Update user demand from request.
     * @param id      String
     * @param request UpdateDemandRequest
     * @return Demand
     */
    public Demand update(String id, UpdateDemandRequest request) {
        Demand demand = findOneById(id);
        return save(updateDemandFromRequest(demand, request));
    }

    /**
     * Save demand
     * @param demand      Demand entity to be saved
     * @return Demand
     */
    public Demand save(Demand demand) {
        return demandRepository.save(demand);
    }

    /**
     * Confirm user demand from request.
     * @param id      String
     * @param request ConfirmDemandRequest
     * @return Demand
     */
    public Demand confirm(String id, ConfirmDemandRequest request) {
        Demand demand = findOneById(id);
        if (request.getStatus() != null) {
            demand.setStatus(AppConstants.DemandStatusEnum.valueOf(request.getStatus()));
        }
        if (request.getStatusMessage() != null) {
            if (request.getStatusMessage().equals("")) {
                request.setStatusMessage(null);
            }
            demand.setStatusMessage(request.getStatusMessage());
        }
        save(demand);
        return demand;
    }

    /**
     * Delete demand by ID.
     * @param id String
     */
    public void delete(String id) {
        delete(findOneById(id));
    }

    /**
     * Delete demand by Entity
     * @param demand Demand entity
     */
    public void delete(Demand demand) {
        demandRepository.delete(demand);
    }

    /**
     * Update demand entity from request.
     * @param demand  Demand
     * @param request UpdateDemandRequest
     * @return Demand
     */
    private Demand updateDemandFromRequest(Demand demand, UpdateDemandRequest request) {
        if (request.getTitle() != null) {
            demand.setTitle(request.getTitle());
        }

        if (request.getContent() != null) {
            demand.setContent(request.getContent());
        }

        if (request.getCategoryId() != null) {
            Category category = categoryService.findOneByIdAndActive(request.getCategoryId());
            demand.setCategory(category);
        }

        if (request.getAddressId() != null) {
            Address address = addressService.findOneByIdAndUserId(request.getAddressId(), demand.getUser().getId());
            demand.setAddress(address);
        }

        if (request.getBeginDate() != null) {
            demand.setBeginDate(LocalDateTime.parse(request.getBeginDate()));
        }

        if (request.getEndDate() != null) {
            demand.setEndDate(LocalDateTime.parse(request.getEndDate()));
        }

        return demand;
    }

    /**
     * Finds demands with end dates that fall within the next 6 hours and match the specified status.
     *
     * @param status AppConstants.DemandStatusEnum
     * @return A list of demands
     */
    public List<Demand> findWithEndDateWithin6Hours(AppConstants.DemandStatusEnum status) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sixHoursFromNow = now.plusHours(HOURS_FROM_NOW);
        return demandRepository.findWithEndDateWithin6Hours(now, sixHoursFromNow, status);
    }
}