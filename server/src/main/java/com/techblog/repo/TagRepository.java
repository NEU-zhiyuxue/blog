package com.techblog.repo;

import com.techblog.domain.Tag;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface TagRepository extends ReactiveCrudRepository<Tag, Long> {
    Mono<Tag> findByName(String name);
}
