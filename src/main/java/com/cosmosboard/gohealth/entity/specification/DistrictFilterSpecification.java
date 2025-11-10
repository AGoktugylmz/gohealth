package com.cosmosboard.gohealth.entity.specification;

import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.specification.criteria.DistrictCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@SuppressWarnings("NullableProblems")
public class DistrictFilterSpecification implements Specification<District> {

    private static final String CITY = "city";

    private static final String ID = "id";

    private static final String NAME = "name";

    private static final String CODE = "code";

    private static final String FORMAT = "%%%s%%";

    private final DistrictCriteria criteria;

    @Override
    public Predicate toPredicate(Root<District> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (criteria == null) {
            return null;
        }

        List<Predicate> predicates = new ArrayList<>();

        if (criteria.getCityId() != null) {
            predicates.add(builder.equal(root.get(CITY).get(ID), criteria.getCityId()));
        }

        if (criteria.getQ() != null) {

            Path<String> city = root.get(CITY);

            predicates.add(
                builder.and(
                    builder.or(
                        builder.like(builder.lower(root.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(city.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(city.get(CODE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase()))
                    )
                )
            );
        }

        return query.where(predicates.toArray(new Predicate[0])).distinct(true).getRestriction();
    }
}
