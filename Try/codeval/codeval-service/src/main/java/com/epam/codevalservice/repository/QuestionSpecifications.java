package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.Question;
import com.epam.codevalservice.model.QuestionFilterCriteria;
import com.epam.codevalservice.model.QuestionStatus;
import com.epam.codevalservice.model.QuestionType;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.Set;

public class QuestionSpecifications {

    private static final String CREATED_AT = "createdAt";

    private QuestionSpecifications() {
    }

    public static Specification<Question> byType(QuestionType type) {
        return (root, query, cb) ->
                type == null ? cb.conjunction() : cb.equal(root.get("questionType"), type);
    }

    public static Specification<Question> byDifficulty(DifficultyLevel level) {
        return (root, query, cb) ->
                level == null ? cb.conjunction() : cb.equal(root.get("difficulty"), level);
    }

    public static Specification<Question> byTag(String tag) {
        return (root, query, cb) -> {
            if (tag == null || tag.isBlank()) return cb.conjunction();
            query.distinct(true);
            var tagJoin = root.join("tags", JoinType.INNER);
            return cb.equal(tagJoin, tag);
        };
    }

    public static Specification<Question> byStatus(QuestionStatus status) {
        return (root, query, cb) ->
                status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Question> byLanguage(String language) {
        return (root, query, cb) ->
                (language == null || language.isBlank()) ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("language")), language.toLowerCase());
    }

    public static Specification<Question> bySearchText(String text) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) return cb.conjunction();
            String pattern = "%" + text.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("codingQuestion")), pattern)
            );
        };
    }

    public static Specification<Question> byCreatedDateRange(Instant from, Instant to) {
        return (root, query, cb) -> {
            if (from == null && to == null) return cb.conjunction();
            if (from == null) return cb.lessThanOrEqualTo(root.get(CREATED_AT), to);
            if (to == null) return cb.greaterThanOrEqualTo(root.get(CREATED_AT), from);
            return cb.between(root.get(CREATED_AT), from, to);
        };
    }

    public static Specification<Question> excludeStatuses(Set<QuestionStatus> statuses) {
        return (root, query, cb) ->
                statuses == null || statuses.isEmpty()
                        ? cb.conjunction()
                        : cb.not(root.get("status").in(statuses));
    }

    public static Specification<Question> byMultipleCriteria(QuestionFilterCriteria criteria) {
        Specification<Question> spec = Specification.where(byType(criteria.getQuestionType()))
            .and(byDifficulty(criteria.getDifficulty()))
                .and(byStatus(criteria.getStatus()))
                .and(byLanguage(criteria.getLanguage()))
                .and(bySearchText(criteria.getSearchText()))
                .and(byCreatedDateRange(criteria.getCreatedAfter(), criteria.getCreatedBefore()));

        if (criteria.getStatus() == null) {
            Set<QuestionStatus> excludedStatuses = criteria.isIncludeDeprecated()
                    ? Set.of(QuestionStatus.ARCHIVED)
                    : Set.of(QuestionStatus.ARCHIVED, QuestionStatus.DEPRECATED);
            spec = spec.and(excludeStatuses(excludedStatuses));
        }

        if (criteria.getTags() != null) {
            for (String tag : criteria.getTags()) {
                spec = spec.and(byTag(tag));
            }
        }

        return spec;
    }
}
