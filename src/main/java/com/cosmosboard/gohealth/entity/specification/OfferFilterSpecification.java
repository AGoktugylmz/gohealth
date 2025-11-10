package com.cosmosboard.gohealth.entity.specification;

import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.specification.criteria.OfferCriteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Path;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("NullableProblems")
public class OfferFilterSpecification implements Specification<Offer> {

    private static final String FORMAT = "%%%s%%";

    private static final String COMPANY = "company";

    private static final String DEMAND = "demand";

    private static final String NAME = "name";

    private static final String ADDRESS = "address";

    private static final String CITY = "city";

    private static final String DISTRICT = "district";

    private static final String CONTENT = "content";

    private static final String SLUG = "slug";

    private static final String DESCRIPTION = "description";

    private static final String CODE = "code";

    private static final String CATEGORY = "category";

    private static final String CATEGORIES = "categories";

    private static final String USER = "user";

    private static final String EMPLOYEES = "employees";

    private static final String EMPLOYEE = "employee";

    private static final String LOCATIONS = "locations";

    private static final String TITLE = "title";

    private static final String STATUS = "status";

    private static final String PRICE = "price";

    private static final String ID = "id";

    private static final String STATUS_MESSAGE = "statusMessage";

    private static final String EMAIL = "email";

    private static final String LAST_NAME = "lastName";

    private static final String GSM = "gsm";

    private final OfferCriteria criteria;

    @Override
    public Predicate toPredicate(Root<Offer> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (criteria == null) {
            return null;
        }

        List<Predicate> predicates = new ArrayList<>();
        String id = "id";
        if (criteria.getUserId() != null) {
            Join<Demand, Company> companyJoin = root.join(COMPANY);
            Join<Company, Employee> employeesJoin = companyJoin.join(EMPLOYEES);
            Join<Employee, User> userJoin = employeesJoin.join(USER);
            predicates.add(
                builder.in(userJoin.get(id)).value(criteria.getUserId())
            );
        }

        if (criteria.getDemandId() != null) {
            predicates.add(
                builder.in(root.get(DEMAND).get(id)).value(criteria.getDemandId())
            );
        }

        if (criteria.getCompanyId() != null) {
            predicates.add(
                builder.in(root.get(COMPANY).get(id)).value(criteria.getCompanyId())
            );
        }

        if (criteria.getPrice() != null) {
            predicates.add(
                builder.equal(root.get(PRICE), criteria.getPrice())
            );
        }

        if (criteria.getStatuses() != null && !criteria.getStatuses().isEmpty()) {
            predicates.add(
                builder.in(root.get(STATUS)).value(criteria.getStatuses())
            );
        }

        if (criteria.getEmployee() != null){
            Path<Employee> employee = root.get(EMPLOYEE);
            Path<Employee> employeeUser = employee.get(USER);
            if (employee.get(USER) != null) {
                predicates.add(
                    builder.and(
                        builder.or(
                            builder.like(builder.lower(employeeUser.get(ID)), String.format(FORMAT,
                                criteria.getEmployee().toLowerCase())),
                            builder.like(builder.lower(employeeUser.get(EMAIL)), String.format(FORMAT,
                                criteria.getEmployee().toLowerCase())),
                            builder.like(builder.lower(employeeUser.get(NAME)), String.format(FORMAT,
                                criteria.getEmployee().toLowerCase())),
                            builder.like(builder.lower(employeeUser.get(LAST_NAME)), String.format(FORMAT,
                                criteria.getEmployee().toLowerCase()))
                        )
                    )
                );
            }
        }

        if (criteria.getCategoryIds() != null && !criteria.getCategoryIds().isEmpty()) {
            Path<Object> demand = root.get(DEMAND);
            Path<Object> category = demand.get(CATEGORY);
            Predicate id1 = builder.in(category.get(ID)).value(criteria.getCategoryIds());
            Predicate name = builder.in(category.get(NAME)).value(criteria.getCategoryIds());
            predicates.add(builder.or(id1, name));
        }

        if (criteria.getQ() != null) {
            Path<String> demand = root.get(DEMAND);
            Path<String> demandCategory = demand.get(CATEGORY);
            Path<String> demandAddress = demand.get(ADDRESS);
            Path<String> demandAddressCity = demandAddress.get(CITY);
            Path<String> demandAddressDistrict = demandAddress.get(DISTRICT);
            Path<String> company = root.get(COMPANY);
            Path<String> companyCity = company.get(CITY);
            Path<String> companyDistrict = company.get(DISTRICT);
            Join<Company, Location> locations = root.join(COMPANY).join(LOCATIONS);
            Join<Location, Category> locationsCategories = locations.join(CATEGORIES);
            Path<String> locationsCity = locations.get(CITY);
            Path<String> locationDistrict = locations.get(DISTRICT);
            Join<Company, Employee> employees = root.join(COMPANY).join(EMPLOYEES);
            Path<String> employeesUser = employees.get(USER);
            Join<Company, Category> companyCategories = root.join(COMPANY).join(CATEGORIES);

            predicates.add(
                builder.and(
                    builder.or(
                        builder.like(builder.lower(demand.get(TITLE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demand.get(CONTENT)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demand.get(STATUS_MESSAGE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandCategory.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandCategory.get(SLUG)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandCategory.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandAddress.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandAddress.get(ADDRESS)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandAddressCity.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandAddressCity.get(CODE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(demandAddressDistrict.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(company.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(company.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(company.get(ADDRESS)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCity.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCity.get(CODE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyDistrict.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locations.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locations.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationsCity.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationsCity.get(CODE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationDistrict.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationsCategories.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationsCategories.get(SLUG)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationsCategories.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationsCategories.get(CONTENT)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(employeesUser.get(EMAIL)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(employeesUser.get(TITLE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(employeesUser.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(employeesUser.get(LAST_NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(employeesUser.get(GSM)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategories.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategories.get(SLUG)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategories.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategories.get(CONTENT)), String.format(FORMAT,
                            criteria.getQ().toLowerCase()))
                        )
                )
            );
        }
        return query.where(predicates.toArray(new Predicate[0])).distinct(true).getRestriction();
    }
}
