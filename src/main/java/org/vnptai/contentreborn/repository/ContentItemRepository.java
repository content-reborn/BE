package org.vnptai.contentreborn.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.vnptai.contentreborn.entity.ContentItem;

import java.util.List;

@Repository
public interface ContentItemRepository extends JpaRepository<ContentItem, String>, JpaSpecificationExecutor<ContentItem> {

    List<ContentItem> findAllByOrderByResurfaceScoreDesc();

    List<ContentItem> findTop5ByOrderByResurfaceScoreDesc();

    @Query("SELECT DISTINCT c.category FROM ContentItem c WHERE c.category IS NOT NULL")
    List<String> findDistinctCategories();
}

