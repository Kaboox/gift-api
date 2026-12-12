package org.example.giftapi.Kid;

import org.example.giftapi.Kid.Model.Kid;
import org.example.giftapi.common.exception.GiftException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Map;

public class KidSpecs {

    public static Specification<Kid> hasId(String providedId) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("id"), providedId));
    }

    public static Specification<Kid> hasName(String providedName) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("firstName"), providedName));
    }

    public static Specification<Kid> hasLastName(String providedLastName) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("lastName"), providedLastName));
    }

    public static Specification<Kid> dateOfBirthBefore(LocalDateTime providedDateOfBirth) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.lessThan(root.get("dateOfBirth"), providedDateOfBirth));
    }

    public static Specification<Kid> hasDateOfBirth(LocalDateTime providedDateOfBirth) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("dateOfBirth"), providedDateOfBirth));
    }

    public static Specification<Kid> buildSpecification(Map<String, String> searchCriteria) {
        if (searchCriteria == null) {
            throw new GiftException("Search criteria cannot be null");
        }
        Specification<Kid> spec = Specification.unrestricted();

        if (StringUtils.hasLength(searchCriteria.get("id"))) {
            spec = spec.and(KidSpecs.hasId(searchCriteria.get("id")));
        }
        if (StringUtils.hasLength(searchCriteria.get("firstName"))) {
            spec = spec.and(KidSpecs.hasName(searchCriteria.get("firstName")));
        }
        if (StringUtils.hasLength(searchCriteria.get("lastName"))) {
            spec = spec.and(KidSpecs.hasLastName(searchCriteria.get("lastName")));
        }
        if (StringUtils.hasLength(searchCriteria.get("dateOfBirth"))) {
            spec = spec.and(KidSpecs.hasDateOfBirth(LocalDateTime.parse(searchCriteria.get("dateOfBirth"))));
        }
        if (StringUtils.hasLength(searchCriteria.get("dateOfBirth"))) {
            spec = spec.and(KidSpecs.dateOfBirthBefore(LocalDateTime.parse(searchCriteria.get("dateOfBirth"))));
        }
        return spec;
    }

}
