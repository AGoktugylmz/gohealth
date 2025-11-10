package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.offer.AssignOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.ConfirmOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.CreateOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.UpdateOfferRequest;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatisticsResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatusInfo;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.OfferFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.OfferCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.OfferRepository;
import com.cosmosboard.gohealth.util.AppConstants;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class OfferService {
    private final OfferRepository offerRepository;

    private final DemandService demandService;

    private final CompanyService companyService;

    private final MessageSourceService messageSourceService;

    private final EmployeeService employeeService;

    /**
     * Count all offers.
     * @return long
     */
    public long count() {
        return offerRepository.count();
    }

    /**
     * Find all offers.
     * @return List of Offer
     */
    public List<Offer> findAll() {
        return offerRepository.findAll();
    }

    /**
     * Find all offers with pagination.
     * @param offerCriteria     OfferCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of Offer
     */
    public Page<Offer> findAll(OfferCriteria offerCriteria, PaginationCriteria paginationCriteria) {
        return offerRepository.findAll(new OfferFilterSpecification(offerCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find one offer by ID.
     * @param id String
     * @return Offer
     */
    public Offer findOneById(String id) {
        return offerRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("offer_not_found")));
    }

    /**
     * Find one offer by Demand ID and Company ID.
     * @param demandId String
     * @return Offer
     */
    public List<Offer> findAllByDemandIdAndCompanyId(String demandId, String companyId) {
        return offerRepository.findAllByDemandIdAndCompanyId(demandId, companyId);
    }

    /**
     * Create offer from request.
     * @param request CreateOfferRequest
     * @return Offer
     */
    public Offer create(CreateOfferRequest request, Demand demand) throws BadRequestException {
        Company company = companyService.findOneById(request.getCompanyId());
        List<Offer> allByDemandIdAndCompanyId = findAllByDemandIdAndCompanyId(request.getDemandId(), request.getCompanyId());
        if (!allByDemandIdAndCompanyId.isEmpty()) {
            if (allByDemandIdAndCompanyId.stream().anyMatch(offer -> offer.getStatus() != AppConstants.OfferStatusEnum.CANCELLED)) {
                String message = messageSourceService.get("offer_already_progress");
                log.error(message);
                throw new BadRequestException(message);
            }
        }
        return save(Offer.builder().company(company).demand(demand).price(request.getPrice()).build());
    }

    public Demand findDemandOneById(String demandId) {
        return demandService.findOneById(demandId);
    }

    /**
     * Update offer from request.
     * @param id      String
     * @param request UpdateOfferRequest
     * @return Offer
     */
    public Offer update(String id, UpdateOfferRequest request, User user) {
        Offer offer = findOneById(id);
        offer.setUpdatedBy(user);
        offer.setStatus(request.getStatus());

        return save(updateOfferFromRequest(offer, request));
    }

    /**
     * Confirm user offer from request.
     * @param id      String
     * @param request ConfirmOfferRequest
     * @return Offer
     */
    public Offer acceptOrReject(String id, ConfirmOfferRequest request) {
        Offer offer = findOneById(id);
        offer.setStatus(AppConstants.OfferStatusEnum.valueOf(request.getStatus()));
        return save(offer);
    }

    /**
     * Delete offer by ID.
     * @param id String
     */
    public void delete(String id) {
        offerRepository.delete(findOneById(id));
    }

    /**
     * Save offer
     * @param offer Offer entity
     * @return saved Offer entity
     */
    public Offer save(Offer offer) {
        return offerRepository.save(offer);
    }

    /**
     * Calculate and retrieve statistics for offers related to a company.
     *
     * @param company       Company.
     * @param maxCategories int.
     * @return OfferStatisticsResponse.
     */
    public OfferStatisticsResponse calculateOfferStatistics(Company company, int maxCategories) {
        long totalDemands = demandService.count();

        long totalAcceptedOffers = offerRepository.countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.ACCEPTED);
        long totalCancelledOffers = offerRepository.countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.CANCELLED);
        long totalFinishedOffers = offerRepository.countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.FINISHED);
        long totalRejectedOffers = offerRepository.countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.REJECTED);
        long totalWaitingOffers = offerRepository.countByCompanyAndStatus(company, AppConstants.OfferStatusEnum.WAITING);

        OfferStatusInfo acceptedInfo = new OfferStatusInfo();
        acceptedInfo.setCount(totalAcceptedOffers);
        acceptedInfo.setCategory(getOfferCategories(company, AppConstants.OfferStatusEnum.ACCEPTED, maxCategories));

        OfferStatusInfo cancelledInfo = new OfferStatusInfo();
        cancelledInfo.setCount(totalCancelledOffers);
        cancelledInfo.setCategory(getOfferCategories(company, AppConstants.OfferStatusEnum.CANCELLED, maxCategories));

        OfferStatusInfo finishedInfo = new OfferStatusInfo();
        finishedInfo.setCount(totalFinishedOffers);
        finishedInfo.setCategory(getOfferCategories(company, AppConstants.OfferStatusEnum.FINISHED, maxCategories));

        OfferStatusInfo rejectedInfo = new OfferStatusInfo();
        rejectedInfo.setCount(totalRejectedOffers);
        rejectedInfo.setCategory(getOfferCategories(company, AppConstants.OfferStatusEnum.REJECTED, maxCategories));

        OfferStatusInfo waitingInfo = new OfferStatusInfo();
        waitingInfo.setCount(totalWaitingOffers);
        waitingInfo.setCategory(getOfferCategories(company, AppConstants.OfferStatusEnum.WAITING, maxCategories));

        OfferStatisticsResponse statisticsResponse = new OfferStatisticsResponse();
        statisticsResponse.setDemands(totalDemands);
        statisticsResponse.getMyOffers().put("Accepted", acceptedInfo);
        statisticsResponse.getMyOffers().put("Cancelled", cancelledInfo);
        statisticsResponse.getMyOffers().put("Finished", finishedInfo);
        statisticsResponse.getMyOffers().put("Rejected", rejectedInfo);
        statisticsResponse.getMyOffers().put("Waiting", waitingInfo);

        return statisticsResponse;
    }

    /**
     * Assigns an offer to an employee based on the given request.
     *
     * @param request AssignOfferRequest.
     * @param user    User.
     * @param offer   Offer.
     * @return OfferResponse .
     */
    public OfferResponse assignOfferToEmployee(AssignOfferRequest request, User user, Offer offer) {
        if (request.getEmployeeId() == null || request.getEmployeeId().isEmpty()) {
            String msg = messageSourceService.get("employee_id_is_required");
            log.error(msg);
            throw new BadRequestException(msg);
        }
        Employee ownerEmployee = getOwnerEmployee(user.getEmployees(), offer.getCompany(), request.getOperation());
        Employee employee = employeeService.findByOneId(request.getEmployeeId());
        if (ownerEmployee.getCompany().getEmployees().stream().noneMatch(e -> Objects.equals(e.getId(), employee.getId()))) {
            String msg = messageSourceService.get("you_are_not_authorized_operation_this_employee", new String[]{request.getOperation()});
            log.error(msg);
            throw new BadRequestException(msg);
        }
        offer.setEmployee(employee);
        return OfferResponse.convert(offerRepository.save(offer), false);
    }

    /**
     * Un assigns an offer from an employee based on the given request.
     *
     * @param request AssignOfferRequest.
     * @param user    User.
     * @param offer   Offer.
     * @return An OfferResponse representing the updated offer after un assignment.
     */
    public OfferResponse unAssignToOffer(AssignOfferRequest request, User user, Offer offer) {
        getOwnerEmployee(user.getEmployees(), offer.getCompany(), request.getOperation());
        if (offer.getEmployee() != null) {
            String formattedDate = getCurrentFormattedDate();
            String updateMessage = formattedDate + " : " + offer.getEmployee().getUser().getEmail() + " is deleted";
            offer.getUpdates().add(updateMessage);

            offer.setEmployee(null);
            return OfferResponse.convert(offerRepository.save(offer), false);
        }
        return OfferResponse.convert(offer, false);
    }

    /**
     * Updates an offer based on the given AssignOfferRequest and user.
     *
     * @param request AssignOfferRequest.
     * @param user    User.
     * @param offer   Offer.
     * @return OfferResponse.
     */
    public OfferResponse updateToOffer(AssignOfferRequest request, User user, Offer offer) {
        boolean employeeOffer = true;
        if (offer.getEmployee() != null) {
            employeeOffer = user.getEmployees().stream()
                    .noneMatch(employee -> Objects.equals(employee.getId(), offer.getEmployee().getId()));
        }
        if (employeeOffer) {
            Employee ownerEmployee = getOwnerEmployee(user.getEmployees(), offer.getCompany(), request.getOperation());
            Employee employee = employeeService.findByOneId(request.getEmployeeId());
            if (ownerEmployee.getCompany().getEmployees().stream().noneMatch(e -> Objects.equals(e.getId(), employee.getId()))) {
                String msg = messageSourceService.get("you_are_not_authorized_operation_this_employee", new String[]{request.getOperation()});
                log.error(msg);
                throw new BadRequestException(msg);
            }
        }
        if (request.getUpdates() != null && !request.getUpdates().isEmpty()) {
            List<String> updatedUpdates = new ArrayList<>();
            String formattedDate = getCurrentFormattedDate();
            for (String update : request.getUpdates()) {
                String updatedUpdate = formattedDate + " : " + update;
                updatedUpdates.add(updatedUpdate);
            }
            offer.getUpdates().addAll(updatedUpdates);
        }
        if (request.getStatus() != null) {
            AppConstants.OfferStatusEnum offerStatusEnum = AppConstants.OfferStatusEnum.getByNameOptional(request.getStatus().toUpperCase());
            if (offerStatusEnum == AppConstants.OfferStatusEnum.COMPLETED || offerStatusEnum == AppConstants.OfferStatusEnum.ACCEPTED) {
                offer.setStatus(offerStatusEnum);
            }
        }
        return OfferResponse.convert(offerRepository.save(offer), false);
    }

    /**
     * Retrieves the current date and time in a formatted string representation.
     *
     * @return A string representing the current date and time in the format "dd.MM.yyyy HH:mm:ss".
     */
    private String getCurrentFormattedDate() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        return now.format(formatter);
    }

    /**
     * Retrieves the owner employee associated with a company from the given list of employees.
     * If no owner employee is found, it throws a BadRequestException.
     *
     * @param employees List of employees
     * @param company   Company.
     * @param operation String.
     * @return Employee.
     */
    private Employee getOwnerEmployee(List<Employee> employees, Company company, String operation) {
        return employees.stream()
                .filter(e -> (e.isOwner() && e.getCompany().equals(company)))
                .findFirst()
                .orElseGet(() -> {
                    String msg = messageSourceService.get("you_are_not_authorized_operation_this_offer", new String[]{operation});
                    log.error(msg);
                    throw new BadRequestException(msg);
                });
    }

    /**
     * Retrieves a list of category names associated with offers of a specific status for a given company.
     * The list is sorted by the number of occurrences in descending order and limited to a maximum number of categories.
     *
     * @param company      Company.
     * @param status       AppConstants.OfferStatusEnum.
     * @param maxCategories int.
     * @return A list of category names.
     */
    private List<String> getOfferCategories(Company company, AppConstants.OfferStatusEnum status, int maxCategories) {
        List<String> categories = new ArrayList<>();

        List<Offer> offers = offerRepository.findByCompanyAndStatus(company, status);

        Map<String, Integer> categoryCountMap = new HashMap<>();

        for (Offer offer : offers) {
            Demand demand = offer.getDemand();
            if (demand != null) {
                Category category = demand.getCategory();
                if (category != null) {
                    String categoryName = category.getName();
                    categoryCountMap.put(categoryName, categoryCountMap.getOrDefault(categoryName, 0) + 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> sortedCategories = categoryCountMap.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .toList();

        int count = 0;
        for (Map.Entry<String, Integer> entry : sortedCategories) {
            categories.add(entry.getKey());
            count++;
            if (count >= maxCategories)
                break;
        }

        return categories;
    }


    /**
     * Update offer entity from request.
     * @param offer  Offer
     * @param request UpdateOfferRequest
     * @return Offer
     */
    private Offer updateOfferFromRequest(Offer offer, UpdateOfferRequest request) {
        if (request.getCompanyId() != null) {
            Company company = companyService.findOneById(request.getCompanyId());
            offer.setCompany(company);
        }

        if (request.getDemandId() != null) {
            Demand demand = demandService.findOneById(request.getDemandId());
            offer.setDemand(demand);
        }

        if (request.getPrice() != null) {
            offer.setPrice(request.getPrice());
        }

        return offer;
    }
}