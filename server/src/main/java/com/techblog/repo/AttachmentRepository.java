package com.techblog.repo;

import com.techblog.domain.Attachment;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface AttachmentRepository extends ReactiveCrudRepository<Attachment, Long> {
    Mono<Attachment> findByStoredName(String storedName);
}
