package com.devops.tp1.dao;

import com.devops.tp1.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ModelRepository extends JpaRepository<Model, Long> {

    Page<Model> findByOwnerId(Long ownerId, Pageable pageable);

    List<Model> findByOwnerId(Long ownerId);

    @Query(value = "select distinct m from Model m join m.tags t where t = :tag",
            countQuery = "select count(distinct m) from Model m join m.tags t where t = :tag")
    Page<Model> findByTag(@Param("tag") String tag, Pageable pageable);

    /** Distinct tags, sorted alphabetically, used by GET /api/tags. */
    @Query("select distinct t from Model m join m.tags t order by t asc")
    List<String> findAllTags();
}
