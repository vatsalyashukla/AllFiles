package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Assessment;
import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssessmentRepository extends JpaRepository<Assessment, String> {

    @Query("SELECT a FROM Assessment a WHERE a.isDeleted = false " +
           "AND (:difficulty IS NULL OR a.difficulty = :difficulty) " +
           "AND (:template IS NULL OR a.template = :template)")
    Page<Assessment> findAllByFilters(
            @Param("difficulty") Difficulty difficulty,
            @Param("template") AssessmentTemplate template,
            Pageable pageable);

    @Query("SELECT a.id FROM Assessment a WHERE a.isDeleted = false " +
           "AND (:difficulty IS NULL OR a.difficulty = :difficulty) " +
           "AND (:template IS NULL OR a.template = :template)")
    Page<String> findAssessmentIdsByFilters(
            @Param("difficulty") Difficulty difficulty,
            @Param("template") AssessmentTemplate template,
            Pageable pageable);

    @Query("SELECT DISTINCT a FROM Assessment a " +
           "LEFT JOIN FETCH a.assessmentQuestions aq " +
           "WHERE a.id IN :ids AND a.isDeleted = false")
    java.util.List<Assessment> findAllWithQuestionsByIdIn(@Param("ids") java.util.List<String> ids);
}
