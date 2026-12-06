package com.techblog.repo;

import com.techblog.domain.KbShareLink;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface KbShareLinkRepository extends ReactiveCrudRepository<KbShareLink, Long> {
    Mono<KbShareLink> findByToken(String token);

    Flux<KbShareLink> findByKbIdOrderByCreatedAtDesc(Long kbId);

    Mono<Void> deleteByKbIdAndId(Long kbId, Long id);
}
