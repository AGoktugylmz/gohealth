package com.cosmosboard.gohealth.entity.specification;

import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.specification.criteria.CategoryCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@SuppressWarnings("NullableProblems")
public class CategoryFilterSpecification implements Specification<Category> {

    private static final String DESCRIPTION = "description";

    private static final String IS_ACTIVE = "isActive";

    private static final String NAME = "name";

    private static final String SLUG = "slug";

    private static final String FORMAT = "%%%s%%";

    private final CategoryCriteria criteria;

    @Override
    public Predicate toPredicate(Root<Category> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        if (criteria == null) {
            return null;
        }

        List<Predicate> predicates = new ArrayList<>();

        if (criteria.getIsActive() != null) {
            predicates.add(builder.equal(root.get(IS_ACTIVE), criteria.getIsActive()));
        }

        if (criteria.getQ() != null) {
            predicates.add(
                builder.and(
                    builder.or(
                        builder.like(builder.lower(root.get(NAME)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(SLUG)), String.format(FORMAT,
                            criteria.getQ().toLowerCase())),
                        builder.like(builder.lower(root.get(DESCRIPTION)), String.format(FORMAT,
                            criteria.getQ().toLowerCase()))
                    )
                )
            );
        }

        return query.where(predicates.toArray(new Predicate[0])).distinct(true).getRestriction();
    }
}
