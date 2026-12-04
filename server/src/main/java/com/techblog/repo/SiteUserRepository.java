package com.techblog.repo;

import com.techblog.domain.SiteUser;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface SiteUserRepository extends ReactiveCrudRepository<SiteUser, Long> {
    Mono<SiteUser> findByUsername(String username);
    Mono<SiteUser> findByAccountSlug(String accountSlug);
}
