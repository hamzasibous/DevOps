package com.devops.tp1.dao;

import com.devops.tp1.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    Page<Evaluation> findByModelId(Long modelId, Pageable pageable);

    Page<Evaluation> findByAuthorId(Long authorId, Pageable pageable);

    List<Evaluation> findByModelId(Long modelId);

    List<Evaluation> findByAuthorId(Long authorId);

    /** Evaluations attached to the models owned by a user (cascade deletion). */
    List<Evaluation> findByModelOwnerId(Long ownerId);
}
