package com.techblog.repo;

import com.techblog.domain.Comment;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface CommentRepository extends ReactiveCrudRepository<Comment, Long> {
    Flux<Comment> findByDocumentIdAndStatusOrderByCreatedAtAsc(Long documentId, String status);

    @Query("SELECT * FROM comment WHERE status = :status ORDER BY created_at DESC")
    Flux<Comment> findByStatus(String status);

    Flux<Comment> findAllByOrderByCreatedAtDesc();
}
