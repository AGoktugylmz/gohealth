package com.cosmosboard.gohealth.entity.specification;

import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.specification.criteria.AddressCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Path;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@SuppressWarnings("NullableProblems")
public class AddressFilterSpecification implements Specification<Address> {

    private static final String ADDRESS = "address";

    private static final String CITY = "city";

    private static final String CODE = "code";

    private static final String DISTRICT = "district";

    private static final String ID = "id";

    private static final String NAME = "name";

    private static final String USER = "user";

    private static final String FORMAT = "%%%s%%";

    private final AddressCriteria criteria;

    @Override
    public Predicate toPredicate(Root<Address> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (criteria == null) {
            return null;
        }

        List<Predicate> predicates = new ArrayList<>();

        if (criteria.getUserId() != null) {
            predicates.add(builder.equal(root.get(USER).get(ID), criteria.getUserId()));
        }

        if (criteria.getQ() != null) {
            Path<String> city = root.get(CITY);
            Path<String> district = root.get(DISTRICT);
            predicates.add(
                builder.and(
                    builder.or(
                        builder.like(builder.lower(root.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(ADDRESS)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(city.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(city.get(CODE)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(district.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase()))
                    )
                )
            );
        }

        return query.where(predicates.toArray(new Predicate[0])).distinct(true).getRestriction();
    }
}
