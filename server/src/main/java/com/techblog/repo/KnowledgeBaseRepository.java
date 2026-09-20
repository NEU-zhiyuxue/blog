package com.techblog.repo;

import com.techblog.domain.KnowledgeBase;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface KnowledgeBaseRepository extends ReactiveCrudRepository<KnowledgeBase, Long> {
    Mono<KnowledgeBase> findByKbSlug(String kbSlug);
    Flux<KnowledgeBase> findAllByOrderBySortOrderAscUpdatedAtDesc();
    Flux<KnowledgeBase> findByOwnerIdOrderBySortOrderAscUpdatedAtDesc(Long ownerId);
    Flux<KnowledgeBase> findByVisibilityOrderBySortOrderAscUpdatedAtDesc(String visibility);
}
