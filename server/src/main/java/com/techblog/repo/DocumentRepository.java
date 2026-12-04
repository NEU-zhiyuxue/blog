package com.techblog.repo;

import com.techblog.domain.Document;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DocumentRepository extends ReactiveCrudRepository<Document, Long> {
    Mono<Document> findByDocSlug(String docSlug);

    Flux<Document> findByKbIdAndDeletedAtIsNullOrderBySortOrderAscUpdatedAtDesc(Long kbId);

    @Query("SELECT * FROM document WHERE kb_id = :kbId AND deleted_at IS NULL AND status = 'published' ORDER BY sort_order ASC, updated_at DESC")
    Flux<Document> findPublishedByKbId(Long kbId);

    @Query("SELECT * FROM document WHERE kb_id = :kbId AND deleted_at IS NULL AND status = 'published' AND kind <> 'group' ORDER BY updated_at DESC LIMIT :limit")
    Flux<Document> findRecentPublishedByKbId(Long kbId, int limit);

    @Query("SELECT * FROM document WHERE deleted_at IS NULL AND status = 'published' AND kind <> 'group' ORDER BY updated_at DESC LIMIT :limit")
    Flux<Document> findRecentPublished(int limit);

    @Query("SELECT * FROM document WHERE deleted_at IS NOT NULL ORDER BY deleted_at DESC")
    Flux<Document> findRecycled();

    @Query("""
            SELECT * FROM document
            WHERE deleted_at IS NULL AND status = 'published' AND kind <> 'group'
              AND (LOWER(title) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(content_text) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY updated_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<Document> searchPublished(String q, int limit, int offset);

    @Query("""
            SELECT COUNT(*) FROM document
            WHERE deleted_at IS NULL AND status = 'published' AND kind <> 'group'
              AND (LOWER(title) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(content_text) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Mono<Long> countSearchPublished(String q);
}
