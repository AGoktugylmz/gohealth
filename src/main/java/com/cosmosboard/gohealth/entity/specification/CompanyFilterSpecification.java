package com.cosmosboard.gohealth.entity.specification;

import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.specification.criteria.CompanyCriteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Join;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("NullableProblems")
public class CompanyFilterSpecification implements Specification<Company> {

    private static final String ADDRESS = "address";

    private static final String CITY = "city";

    private static final String CATEGORIES = "categories";

    private static final String CODE = "code";

    private static final String CONTENT = "content";

    private static final String DESCRIPTION = "description";

    private static final String DISTRICT = "district";

    private static final String EMAIL = "email";


    private static final String EMPLOYEES = "employees";

    private static final String FORMAT = "%%%s%%";

    private static final String GSM = "gsm";

    private static final String ID = "id";

    private static final String LAST_NAME = "lastName";

    private static final String LOCATIONS = "locations";

    private static final String NAME = "name";

    private static final String SLUG = "slug";

    private static final String TITLE = "title";

    private static final String USER = "user";

    private final CompanyCriteria criteria;

    @Override
    public Predicate toPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (criteria == null) {
            return null;
        }

        List<Predicate> predicates = new ArrayList<>();

        if (criteria.getCityID() != null) {
            predicates.add(
                builder.in(root.get(CITY).get(ID)).value(criteria.getCityID())
            );
        }

        if (criteria.getDistrictID() != null) {
            predicates.add(
                builder.in(root.get(DISTRICT).get(ID)).value(criteria.getDistrictID())
            );
        }

        if (criteria.getEmployees() != null) {
            predicates.add(
                builder.in(root.join(EMPLOYEES).get(USER).get(ID)).value(criteria.getEmployees())
            );
        }

        if (criteria.getLocations() != null) {
            predicates.add(
                builder.equal(root.get(LOCATIONS).get(ID), criteria.getLocations())
            );
        }

        if (criteria.getQ() != null) {

            Path<String> city = root.get(CITY);
            Path<String> district = root.get(DISTRICT);
            Join<Company, Location> locations = root.join(LOCATIONS);
            Path<String> locationCity = locations.get(CITY);
            Path<String> locationDistrict = locations.get(DISTRICT);
            Join<Location, Category> locationCategories = locations.join(CATEGORIES);
            Join<Company, Employee> employees = root.join(EMPLOYEES);
            Path<String> user = employees.get(USER);
            Join<Company, Category> companyCategory = root.join(CATEGORIES);

            predicates.add(
                builder.and(
                    builder.or(
                        builder.like(builder.lower(root.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(DESCRIPTION)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(ADDRESS)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(city.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(city.get(CODE)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(district.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locations.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locations.get(DESCRIPTION)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationCity.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationCity.get(CODE)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationDistrict.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationCategories.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationCategories.get(SLUG)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationCategories.get(DESCRIPTION)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(locationCategories.get(CONTENT)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(user.get(EMAIL)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(user.get(TITLE)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(user.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(user.get(LAST_NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(user.get(GSM)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategory.get(NAME)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategory.get(SLUG)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategory.get(DESCRIPTION)), String.format(FORMAT,
                                criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(companyCategory.get(CONTENT)), String.format(FORMAT,
                                criteria.getQ().toLowerCase()))
                    )
                )
            );
        }

        return query.where(predicates.toArray(new Predicate[0])).distinct(true).getRestriction();
    }
}
