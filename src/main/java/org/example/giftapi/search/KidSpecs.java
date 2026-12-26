package org.example.giftapi.search;

import org.example.giftapi.model.Kid;
import org.example.giftapi.exception.GiftException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;


public class KidSpecs {

    public static Specification<Kid> from(KidSearchCriteria criteria) {
        if (criteria == null) {
            throw new GiftException("Search criteria cannot be null");
        }
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.id() != null) {
                predicates.add(cb.equal(root.get("id"), criteria.id()));
            }
            if (StringUtils.hasText(criteria.firstName())) {
                predicates.add(cb.equal(root.get("firstName"), criteria.firstName().trim()));
            }
            if (StringUtils.hasText(criteria.lastName())) {
                predicates.add(cb.equal(root.get("lastName"), criteria.lastName().trim()));
            }
            if (criteria.dateOfBirth() != null) {
                predicates.add(cb.equal(root.get("dateOfBirth"), criteria.dateOfBirth()));
            }
            if (criteria.dateOfBirthBefore() != null) {
                predicates.add(cb.lessThan(root.get("dateOfBirth"), criteria.dateOfBirthBefore()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
