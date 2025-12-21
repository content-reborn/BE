package org.vnptai.contentreborn.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vnptai.contentreborn.entity.SocialPost;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SocialPostRepository extends JpaRepository<SocialPost, Long> {

    Optional<SocialPost> findByDocId(String docId);

    boolean existsByDocId(String docId);

    List<SocialPost> findAllByDocIdIn(List<String> docIds);

    // Search with multiple filters using native query
    @Query(value = """
        SELECT * FROM social_post sp 
        WHERE (:searchText IS NULL OR 
               LOWER(CAST(sp.title AS TEXT)) LIKE LOWER(CONCAT('%', CAST(:searchText AS TEXT), '%')) OR 
               LOWER(CAST(sp.content AS TEXT)) LIKE LOWER(CONCAT('%', CAST(:searchText AS TEXT), '%')) OR
               LOWER(CAST(sp.description AS TEXT)) LIKE LOWER(CONCAT('%', CAST(:searchText AS TEXT), '%')))
        AND (:dataSource IS NULL OR sp.data_source = :dataSource)
        AND (:docType IS NULL OR sp.doc_type = :docType)
        AND (:domain IS NULL OR sp.domain = :domain)
        AND (:senti IS NULL OR sp.senti = :senti)
        AND (CAST(:fromDate AS TIMESTAMP) IS NULL OR sp.create_date >= :fromDate)
        AND (CAST(:toDate AS TIMESTAMP) IS NULL OR sp.create_date <= :toDate)
        ORDER BY sp.create_date DESC
    """, nativeQuery = true)
    Page<SocialPost> searchPosts(
            @Param("searchText") String searchText,
            @Param("dataSource") String dataSource,
            @Param("docType") String docType,
            @Param("domain") String domain,
            @Param("senti") String senti,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );

    // Get distinct values for filters
    @Query("SELECT DISTINCT sp.dataSource FROM SocialPost sp WHERE sp.dataSource IS NOT NULL ORDER BY sp.dataSource")
    List<String> findDistinctDataSources();

    @Query("SELECT DISTINCT sp.docType FROM SocialPost sp WHERE sp.docType IS NOT NULL ORDER BY sp.docType")
    List<String> findDistinctDocTypes();

    @Query("SELECT DISTINCT sp.domain FROM SocialPost sp WHERE sp.domain IS NOT NULL ORDER BY sp.domain")
    List<String> findDistinctDomains();

    @Query("SELECT DISTINCT sp.senti FROM SocialPost sp WHERE sp.senti IS NOT NULL ORDER BY sp.senti")
    List<String> findDistinctSentiments();

    // Statistics
    long countByDataSource(String dataSource);
    long countBySenti(String senti);

}
