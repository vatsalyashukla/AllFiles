package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Question;
import com.epam.codevalservice.model.QuestionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID>, JpaSpecificationExecutor<Question> {

	Optional<Question> findByTitle(String title);

	List<Question> findByStatus(QuestionStatus status);

	Page<Question> findByTagsContaining(String tag, Pageable pageable);
}
