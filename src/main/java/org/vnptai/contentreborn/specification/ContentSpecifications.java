package org.vnptai.contentreborn.specification;

import org.springframework.data.jpa.domain.Specification;
import org.vnptai.contentreborn.dto.ContentFilterDTO;
import org.vnptai.contentreborn.entity.ContentItem;
import org.vnptai.contentreborn.entity.RiskType;

public class ContentSpecifications {

    public static Specification<ContentItem> withFilters(ContentFilterDTO filter) {
        return Specification
                .where(searchTextContains(filter.getSearchText()))
                .and(categoryEquals(filter.getCategory()))
                .and(scoreInRange(filter.getMinScore(), filter.getMaxScore()))
                .and(hasRisk(filter.getRisk()));
    }

    private static Specification<ContentItem> searchTextContains(String searchText) {
        return (root, query, cb) -> {
            if (searchText == null || searchText.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + searchText.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("excerpt")), pattern)
            );
        };
    }

    private static Specification<ContentItem> categoryEquals(String category) {
        return (root, query, cb) -> {
            if (category == null || category.isBlank() || "All".equalsIgnoreCase(category)) {
                return cb.conjunction();
            }
            return cb.equal(root.get("category"), category);
        };
    }

    private static Specification<ContentItem> scoreInRange(Integer minScore, Integer maxScore) {
        return (root, query, cb) -> {
            int min = minScore != null ? minScore : 0;
            int max = maxScore != null ? maxScore : 100;
            return cb.between(root.get("resurfaceScore"), min, max);
        };
    }

    private static Specification<ContentItem> hasRisk(String risk) {
        return (root, query, cb) -> {
            if (risk == null || risk.isBlank() || "All".equalsIgnoreCase(risk)) {
                return cb.conjunction();
            }
            try {
                RiskType riskType = RiskType.valueOf(risk);
                return cb.isMember(riskType, root.get("risks"));
            } catch (IllegalArgumentException e) {
                return cb.conjunction();
            }
        };
    }
}

