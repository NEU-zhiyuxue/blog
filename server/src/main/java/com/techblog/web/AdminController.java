package com.techblog.web;

import com.techblog.service.AuthService;
import com.techblog.service.CommentService;
import com.techblog.service.DocumentService;
import com.techblog.service.KbShareService;
import com.techblog.service.KnowledgeBaseService;
import com.techblog.service.UploadService;
import com.techblog.web.dto.CommentRequest;
import com.techblog.web.dto.DocRequest;
import com.techblog.web.dto.KbRequest;
import com.techblog.web.dto.LoginRequest;
import com.techblog.web.dto.ShareRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AuthService authService;
    private final KnowledgeBaseService kbService;
    private final DocumentService documentService;
    private final CommentService commentService;
    private final UploadService uploadService;
    private final KbShareService shareService;

    public AdminController(
            AuthService authService,
            KnowledgeBaseService kbService,
            DocumentService documentService,
            CommentService commentService,
            UploadService uploadService,
            KbShareService shareService
    ) {
        this.authService = authService;
        this.kbService = kbService;
        this.documentService = documentService;
        this.commentService = commentService;
        this.uploadService = uploadService;
        this.shareService = shareService;
    }

    @PostMapping("/login")
    public Mono<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public Mono<Map<String, Object>> me(Authentication auth) {
        return authService.requireUser(auth.getName()).map(u -> Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "accountSlug", u.getAccountSlug(),
                "displayName", u.getDisplayName()
        ));
    }

    @GetMapping("/knowledge-bases")
    public Mono<Map<String, Object>> listKb() {
        return kbService.adminListMaps().map(list -> Map.of("items", list));
    }

    @PostMapping("/knowledge-bases")
    public Mono<Map<String, Object>> createKb(Authentication auth, @Valid @RequestBody KbRequest req) {
        return authService.requireUser(auth.getName())
                .flatMap(u -> kbService.create(u, req))
                .map(kb -> Map.of("ok", true, "item", kbService.toKbMap(kb)));
    }

    @PutMapping("/knowledge-bases/{id}")
    public Mono<Map<String, Object>> updateKb(@PathVariable Long id, @Valid @RequestBody KbRequest req) {
        return kbService.update(id, req).map(kb -> Map.of("ok", true, "item", kbService.toKbMap(kb)));
    }

    @DeleteMapping("/knowledge-bases/{id}")
    public Mono<Map<String, Object>> deleteKb(@PathVariable Long id) {
        return kbService.delete(id).thenReturn(Map.of("ok", true));
    }

    @GetMapping("/knowledge-bases/{kbId}/shares")
    public Mono<Map<String, Object>> listShares(@PathVariable Long kbId) {
        return shareService.list(kbId).map(items -> Map.of("items", items));
    }

    @PostMapping("/knowledge-bases/{kbId}/shares")
    public Mono<Map<String, Object>> createShare(@PathVariable Long kbId, @Valid @RequestBody ShareRequest req) {
        return shareService.create(kbId, req.duration()).map(item -> Map.of("ok", true, "item", item));
    }

    @DeleteMapping("/knowledge-bases/{kbId}/shares/{shareId}")
    public Mono<Map<String, Object>> deleteShare(@PathVariable Long kbId, @PathVariable Long shareId) {
        return shareService.delete(kbId, shareId).thenReturn(Map.of("ok", true));
    }

    @GetMapping("/knowledge-bases/{kbId}/documents")
    public Mono<Map<String, Object>> listDocs(@PathVariable Long kbId) {
        return documentService.listByKb(kbId)
                .flatMap(documentService::toAdminMap)
                .collectList()
                .map(items -> Map.of("items", items));
    }

    @PostMapping("/knowledge-bases/{kbId}/documents")
    public Mono<Map<String, Object>> createDoc(@PathVariable Long kbId, @RequestBody DocRequest req) {
        return documentService.create(kbId, req).map(item -> Map.of("ok", true, "item", item));
    }

    @GetMapping("/documents/{id}")
    public Mono<Map<String, Object>> getDoc(@PathVariable Long id) {
        return documentService.getAdmin(id).flatMap(documentService::toAdminMap);
    }

    @PutMapping("/documents/{id}")
    public Mono<Map<String, Object>> updateDoc(@PathVariable Long id, @RequestBody DocRequest req) {
        return documentService.update(id, req).map(item -> Map.of("ok", true, "item", item));
    }

    @DeleteMapping("/documents/{id}")
    public Mono<Map<String, Object>> softDeleteDoc(@PathVariable Long id) {
        return documentService.softDelete(id).thenReturn(Map.of("ok", true));
    }

    @GetMapping("/recycle")
    public Mono<Map<String, Object>> recycle() {
        return documentService.listRecycled().collectList().map(items -> Map.of("items", items));
    }

    @PostMapping("/recycle/{id}/restore")
    public Mono<Map<String, Object>> restore(@PathVariable Long id) {
        return documentService.restore(id).map(item -> Map.of("ok", true, "item", item));
    }

    @DeleteMapping("/recycle/{id}")
    public Mono<Map<String, Object>> hardDelete(@PathVariable Long id) {
        return documentService.hardDelete(id).thenReturn(Map.of("ok", true));
    }

    @GetMapping("/tags")
    public Mono<Map<String, Object>> tags() {
        return documentService.listTags()
                .map(t -> Map.of("id", t.getId(), "name", t.getName()))
                .collectList()
                .map(items -> Map.of("items", items));
    }

    @GetMapping("/comments")
    public Mono<Map<String, Object>> comments(@RequestParam(required = false) String status) {
        return commentService.listAdmin(status).collectList().map(items -> Map.of("items", items));
    }

    @PutMapping("/comments/{id}")
    public Mono<Map<String, Object>> moderateComment(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return commentService.moderate(id, body.getOrDefault("status", "approved"))
                .map(item -> Map.of("ok", true, "item", item));
    }

    @DeleteMapping("/comments/{id}")
    public Mono<Map<String, Object>> deleteComment(@PathVariable Long id) {
        return commentService.delete(id).thenReturn(Map.of("ok", true));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<Map<String, Object>> upload(@RequestPart("file") FilePart file) {
        return uploadService.upload(file).map(item -> Map.of("ok", true, "item", item));
    }
}
