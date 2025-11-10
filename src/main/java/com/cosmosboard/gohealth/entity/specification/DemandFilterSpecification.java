package com.cosmosboard.gohealth.entity.specification;

import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.specification.criteria.DemandCriteria;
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
public class DemandFilterSpecification implements Specification<Demand> {

    private static final String ID = "id";

    private static final String FORMAT = "%%%s%%";

    private static final String CATEGORY = "category";

    private static final String NAME = "name";

    private static final String ADDRESS = "address";

    private static final String CITY = "city";

    private static final String TITLE = "title";

    private static final String STATUS = "status";

    private static final String CONTENT = "content";

    private static final String STATUS_MESSAGE = "statusMessage";

    private static final String EMAIL = "email";

    private static final String LAST_NAME = "lastName";

    private static final String GSM = "gsm";

    private static final String DESCRIPTION = "description";

    private static final String SLUG = "slug";

    private static final String CODE = "code";

    private static final String DISTRICT = "district";

    private static final String USER = "user";

    private static final String LOCATIONS = "locations";

    private static final String CREATED_AT = "createdAt";

    private static final String BEGIN_DATE= "beginDate";

    private static final String END_DATE = "endDate";

    private final DemandCriteria criteria;



    @Override
    public Predicate toPredicate(Root<Demand> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (criteria == null) {
            return null;
        }

        List<Predicate> predicates = new ArrayList<>();

        if (criteria.getCategoryIds() != null) {
            predicates.add(
                builder.in(root.get(CATEGORY).get(ID)).value(criteria.getCategoryIds())
            );
        }

        if (criteria.getAddressIds() != null) {
            predicates.add(
                builder.in(root.get(ADDRESS).get(ID)).value(criteria.getAddressIds())
            );
        }

        if (criteria.getLocationIds() != null && !criteria.getLocationIds().isEmpty()) {
            Join<Demand, Category> categoryJoin = root.join(CATEGORY);
            Join<Category, Location> locationsJoin = categoryJoin.join(LOCATIONS);
            predicates.add(
                builder.in(locationsJoin.get(ID)).value(criteria.getLocationIds())
            );
        }

        if (criteria.getUserId() != null) {
            predicates.add(
                builder.equal(root.get(USER).get(ID), criteria.getUserId())
            );
        }

        if (criteria.getBeginDate() != null) {
            predicates.add(
                builder.greaterThanOrEqualTo(root.get(BEGIN_DATE), criteria.getBeginDate())
            );
        }

        if (criteria.getEndDate() != null) {
            predicates.add(
                builder.lessThanOrEqualTo(root.get(END_DATE), criteria.getEndDate())
            );
        }

        if (criteria.getStatuses() != null && !criteria.getStatuses().isEmpty()) {
            predicates.add(
                builder.in(root.get(STATUS)).value(criteria.getStatuses())
            );
        }

        if (criteria.getCreatedAtStart() != null) {
            predicates.add(
                builder.greaterThanOrEqualTo(root.get(CREATED_AT), criteria.getCreatedAtStart())
            );
        }

        if (criteria.getCreatedAtEnd() != null) {
            predicates.add(
                builder.lessThanOrEqualTo(root.get(CREATED_AT), criteria.getCreatedAtEnd())
            );
        }

        if (criteria.getQ() != null) {

            Path<String> user = root.get(USER);
            Path<String> category = root.get(CATEGORY);
            Path<String> address = root.get(ADDRESS);
            Path<String> addressCity = address.get(CITY);

            predicates.add(
                builder.and(
                    builder.or(
                        builder.like(builder.lower(root.get(TITLE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(CONTENT)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(STATUS_MESSAGE)), String.format(FORMAT,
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
                        builder.like(builder.lower(category.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(category.get(SLUG)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(category.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(addressCity.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(addressCity.get(CODE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(address.get(DISTRICT).get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(address.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(address.get(ADDRESS)), String.format(FORMAT,
                            criteria.getQ().toLowerCase()))
                    )
                )
            );
        }

        return query.where(predicates.toArray(new Predicate[0])).distinct(true).getRestriction();
    }
}
