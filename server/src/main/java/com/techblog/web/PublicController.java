package com.techblog.web;

import com.techblog.service.CommentService;
import com.techblog.service.DocumentService;
import com.techblog.service.KbShareService;
import com.techblog.service.KnowledgeBaseService;
import com.techblog.web.dto.CommentRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final DocumentService documentService;
    private final KnowledgeBaseService kbService;
    private final CommentService commentService;
    private final KbShareService shareService;

    public PublicController(
            DocumentService documentService,
            KnowledgeBaseService kbService,
            CommentService commentService,
            KbShareService shareService
    ) {
        this.documentService = documentService;
        this.kbService = kbService;
        this.commentService = commentService;
        this.shareService = shareService;
    }

    @GetMapping("/home")
    public Mono<Map<String, Object>> home() {
        return documentService.home();
    }

    @GetMapping("/search")
    public Mono<Map<String, Object>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return documentService.search(q, page, size);
    }

    @GetMapping("/kb/{kb}")
    public Mono<Map<String, Object>> kb(@PathVariable String kb) {
        return kbService.publicKbPage(kb);
    }

    @GetMapping("/kb/{kb}/{doc}")
    public Mono<Map<String, Object>> doc(@PathVariable String kb, @PathVariable String doc) {
        return documentService.publicDoc(kb, doc);
    }

    @GetMapping("/share/{token}")
    public Mono<Map<String, Object>> sharedKb(@PathVariable String token) {
        return shareService.sharedKbPage(token);
    }

    @GetMapping("/share/{token}/{doc}")
    public Mono<Map<String, Object>> sharedDoc(@PathVariable String token, @PathVariable String doc) {
        return shareService.sharedDoc(token, doc);
    }

    @GetMapping("/documents/{id}/comments")
    public Mono<Map<String, Object>> comments(@PathVariable Long id) {
        return commentService.approvedForDoc(id).collectList().map(items -> Map.of("items", items));
    }

    @PostMapping("/documents/{id}/comments")
    public Mono<Map<String, Object>> submitComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest req
    ) {
        return commentService.submit(id, req).map(item -> Map.of("ok", true, "item", item));
    }
}
