package com.techblog.service;

import com.techblog.domain.Comment;
import com.techblog.repo.CommentRepository;
import com.techblog.repo.DocumentRepository;
import com.techblog.web.ApiException;
import com.techblog.web.dto.CommentRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class CommentService {
    private final CommentRepository commentRepo;
    private final DocumentRepository docRepo;

    public CommentService(CommentRepository commentRepo, DocumentRepository docRepo) {
        this.commentRepo = commentRepo;
        this.docRepo = docRepo;
    }

    public Mono<Map<String, Object>> submit(Long documentId, CommentRequest req) {
        return docRepo.findById(documentId)
                .filter(d -> d.getDeletedAt() == null && "published".equals(d.getStatus()))
                .switchIfEmpty(Mono.error(ApiException.notFound("文档不存在")))
                .flatMap(d -> {
                    Comment c = new Comment();
                    c.setDocumentId(documentId);
                    c.setAuthorName(req.authorName().trim());
                    c.setContent(req.content().trim());
                    c.setStatus("pending");
                    c.setCreatedAt(Instant.now());
                    return commentRepo.save(c).map(this::toMap);
                });
    }

    public Flux<Map<String, Object>> approvedForDoc(Long documentId) {
        return commentRepo.findByDocumentIdAndStatusOrderByCreatedAtAsc(documentId, "approved")
                .map(this::toMap);
    }

    public Flux<Map<String, Object>> listAdmin(String status) {
        Flux<Comment> flux = (status == null || status.isBlank())
                ? commentRepo.findAllByOrderByCreatedAtDesc()
                : commentRepo.findByStatus(status);
        return flux.map(this::toMap);
    }

    public Mono<Map<String, Object>> moderate(Long id, String status) {
        if (!"approved".equals(status) && !"rejected".equals(status) && !"pending".equals(status)) {
            return Mono.error(ApiException.badRequest("无效状态"));
        }
        return commentRepo.findById(id)
                .switchIfEmpty(Mono.error(ApiException.notFound("评论不存在")))
                .flatMap(c -> {
                    c.setStatus(status);
                    return commentRepo.save(c).map(this::toMap);
                });
    }

    public Mono<Void> delete(Long id) {
        return commentRepo.deleteById(id);
    }

    private Map<String, Object> toMap(Comment c) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", c.getId());
        m.put("documentId", c.getDocumentId());
        m.put("authorName", c.getAuthorName());
        m.put("content", c.getContent());
        m.put("status", c.getStatus());
        m.put("createdAt", c.getCreatedAt());
        return m;
    }
}
